package br.com.fiapx.ms_fiapx_video_api.adapters.controllers;

import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase;
import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase.CreateVideoCommand;
import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase.CreatedVideo;
import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.Map;

import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.newVideo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VideoController.class)
@TestPropertySource(properties = {
        "fiapx.provisional-user.id=configured-user",
        "fiapx.provisional-user.email=configured@example.com"
})
class VideoControllerTest {

    private static final String VALID_BODY = """
            {"originalFilename": "ferias.mp4", "sizeBytes": 1048576}""";
    private static final PresignedUpload UPLOAD = new PresignedUpload("https://s3/upload", "PUT",
            Map.of("Content-Type", "video/mp4"), Instant.parse("2026-01-10T08:00:00Z"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateVideoUseCase createVideoUseCase;

    @Test
    void shouldReturn201WithVideoAndUpload() throws Exception {
        var video = givenCreatedVideo();

        create(VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(video.getId().toString()))
                .andExpect(jsonPath("$.originalFilename").value("ferias.mp4"))
                .andExpect(jsonPath("$.status").value("AWAITING_UPLOAD"))
                .andExpect(jsonPath("$.createdAt").value(video.getCreatedAt().toString()))
                .andExpect(jsonPath("$.upload.url").value("https://s3/upload"))
                .andExpect(jsonPath("$.upload.method").value("PUT"))
                .andExpect(jsonPath("$.upload.headers['Content-Type']").value("video/mp4"))
                .andExpect(jsonPath("$.upload.expiresAt").value("2026-01-10T08:00:00Z"));
    }

    @Test
    void shouldNotExposeUserNorFileKey() throws Exception {
        givenCreatedVideo();

        create(VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$..userId").isEmpty())
                .andExpect(jsonPath("$..userEmail").isEmpty())
                .andExpect(jsonPath("$..originalFileKey").isEmpty());
    }

    @Test
    void shouldUseProvisionalUserEvenWhenRequestSendsAnother() throws Exception {
        givenCreatedVideo();

        create("""
                {"originalFilename": "ferias.mp4", "sizeBytes": 10,
                 "userId": "intruso", "userEmail": "intruso@example.com"}""")
                .andExpect(status().isCreated());

        verify(createVideoUseCase).execute(
                new CreateVideoCommand("configured-user", "configured@example.com", "ferias.mp4", 10L));
    }

    @Test
    void shouldReturn400ProblemDetailWhenVideoDataIsInvalid() throws Exception {
        when(createVideoUseCase.execute(any())).thenThrow(new InvalidVideoDataException("Formato não aceito"));

        create(VALID_BODY)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Dados do vídeo inválidos"))
                .andExpect(jsonPath("$.detail").value("Formato não aceito"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "", "{\"originalFilename\": \"a.mp4\", \"sizeBytes\": \"abc\"}"})
    void shouldReturn400ProblemDetailInPortugueseWhenBodyIsMalformed(String body) throws Exception {
        create(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.detail").value(
                        "O corpo da requisição deve ser um JSON válido, com originalFilename e sizeBytes"));
    }

    @Test
    void shouldReturn500WithoutTechnicalDetailWhenUnexpectedErrorHappens() throws Exception {
        when(createVideoUseCase.execute(any())).thenThrow(new IllegalStateException("conexão recusada em db:5432"));

        create(VALID_BODY)
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(jsonPath("$.upload").doesNotExist())
                .andExpect(content().string(not(containsString("db:5432"))));
    }

    private Video givenCreatedVideo() {
        var video = newVideo();
        when(createVideoUseCase.execute(any())).thenReturn(new CreatedVideo(video, UPLOAD));
        return video;
    }

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/api/v1/videos").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
