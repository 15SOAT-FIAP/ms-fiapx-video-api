package br.com.fiapx.ms_fiapx_video_api.adapters.controllers;

import br.com.fiapx.ms_fiapx_video_api.TestcontainersConfiguration;
import br.com.fiapx.ms_fiapx_video_api.adapters.gateways.JpaVideoRepository;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CreateVideoRollbackIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaVideoRepository jpa;

    @MockitoBean
    private VideoStorage storage;

    @Test
    void shouldNotKeepVideoWhenUrlGenerationFails() throws Exception {
        when(storage.presignUpload(anyString(), anyString(), anyLong()))
                .thenThrow(new IllegalStateException("credencial da AWS expirada"));
        var before = jpa.count();

        mockMvc.perform(post("/api/v1/videos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalFilename\": \"ferias.mp4\", \"sizeBytes\": 10}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("credencial"))));

        verify(storage).presignUpload(anyString(), anyString(), anyLong());
        assertThat(jpa.count()).isEqualTo(before);
    }
}
