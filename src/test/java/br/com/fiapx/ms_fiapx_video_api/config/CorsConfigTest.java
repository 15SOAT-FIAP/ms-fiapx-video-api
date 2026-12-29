package br.com.fiapx.ms_fiapx_video_api.config;

import br.com.fiapx.ms_fiapx_video_api.adapters.controllers.VideoController;
import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VideoController.class)
class CorsConfigTest {

    private static final String FRONTEND = "http://localhost:5173";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateVideoUseCase createVideoUseCase;

    @Nested
    @TestPropertySource(properties = "fiapx.cors.allowed-origins=" + FRONTEND)
    class WithConfiguredOrigin {

        @Test
        void shouldAllowConfiguredOrigin() throws Exception {
            preflightFrom(FRONTEND)
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND));
        }

        @Test
        void shouldNotAllowOtherOrigin() throws Exception {
            preflightFrom("http://example.com")
                    .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        }
    }

    @Nested
    @ActiveProfiles("k8s")
    class WithoutOrigin {

        @Test
        void shouldNotRejectRequestForwardedByApiGateway() throws Exception {
            mockMvc.perform(post("/api/v1/videos")
                            .header(HttpHeaders.ORIGIN, FRONTEND)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{"))
                    .andExpect(status().isBadRequest())
                    .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        }

        @Test
        void shouldNotAllowAnyOriginWhenNoneIsConfigured() throws Exception {
            preflightFrom(FRONTEND)
                    .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        }
    }

    private ResultActions preflightFrom(String origin) throws Exception {
        return mockMvc.perform(options("/api/v1/videos")
                .header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"));
    }
}
