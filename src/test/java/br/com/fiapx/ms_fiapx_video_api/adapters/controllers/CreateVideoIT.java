package br.com.fiapx.ms_fiapx_video_api.adapters.controllers;

import br.com.fiapx.ms_fiapx_video_api.S3TestcontainersConfiguration;
import br.com.fiapx.ms_fiapx_video_api.TestcontainersConfiguration;
import br.com.fiapx.ms_fiapx_video_api.adapters.gateways.JpaVideoRepository;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStatus;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Em TRACE o Spring registra o corpo inteiro das respostas, o pior caso para o vazamento da URL em log
@SpringBootTest(properties = "logging.level.org.springframework.web=TRACE")
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, S3TestcontainersConfiguration.class})
@ExtendWith(OutputCaptureExtension.class)
class CreateVideoIT {

    private static final byte[] FILE = "conteudo do video".getBytes(StandardCharsets.UTF_8);
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaVideoRepository jpa;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private S3Client s3Client;

    @Value("${fiapx.storage.bucket}")
    private String bucket;

    @Value("${fiapx.provisional-user.id}")
    private String provisionalUserId;

    @Value("${fiapx.provisional-user.email}")
    private String provisionalUserEmail;

    @Test
    void shouldPersistVideoAndExpireUrlInOneHour() throws Exception {
        var created = createVideo("ferias.mp4", 1_048_576);

        var saved = jpa.findById(created.id()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(VideoStatus.AWAITING_UPLOAD);
        assertThat(saved.getOriginalFilename()).isEqualTo("ferias.mp4");
        assertThat(saved.getUserId()).isEqualTo(provisionalUserId);
        assertThat(saved.getUserEmail()).isEqualTo(provisionalUserEmail);
        assertThat(created.expiresAt())
                .isCloseTo(Instant.now().plus(Duration.ofHours(1)), within(Duration.ofSeconds(30)));
    }

    @Test
    void shouldCreateTwoVideosWhenRequestIsRepeated() throws Exception {
        var before = jpa.count();

        var first = createVideo("ferias.mp4", 10);
        var second = createVideo("ferias.mp4", 10);

        assertThat(first.id()).isNotEqualTo(second.id());
        assertThat(jpa.count()).isEqualTo(before + 2);
    }

    @ParameterizedTest
    @MethodSource("invalidBodies")
    void shouldReturn400AndNotPersistWhenRequestIsInvalid(String body) throws Exception {
        var before = jpa.count();

        create(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        assertThat(jpa.count()).isEqualTo(before);
    }

    static Stream<String> invalidBodies() {
        return Stream.of(
                "{\"sizeBytes\": 10}",
                body("   ", 10),
                body("a".repeat(252) + ".mp4", 10),
                body("a\\u0000.mp4", 10),
                body("a.pdf", 10),
                body("video", 10),
                "{\"originalFilename\": \"a.mp4\"}",
                body("a.mp4", 0),
                body("a.mp4", -1),
                body("a.mp4", 524_288_001));
    }

    @Test
    void shouldReturn201WhenSizeIsExactly500Mb() throws Exception {
        create(body("a.mp4", 524_288_000)).andExpect(status().isCreated());
    }

    @Test
    void shouldStoreFileInOriginalFileKeyWhenUploadingWithReturnedHeaders() throws Exception {
        var created = createVideo("ferias.mp4", FILE.length);

        var response = put(created.url(), created.contentType(), FILE);

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        var fileKey = jpa.findById(created.id()).orElseThrow().getOriginalFileKey();
        var stored = s3Client.getObjectAsBytes(request -> request.bucket(bucket).key(fileKey));
        assertThat(stored.asByteArray()).isEqualTo(FILE);
        assertThat(stored.response().contentType()).isEqualTo("video/mp4");
    }

    @Test
    void shouldRejectUrlWhenReadingOrWritingAnotherObject() throws Exception {
        var created = createVideo("ferias.mp4", FILE.length);
        var otherObject = created.url().replace(created.id().toString(), UUID.randomUUID().toString());

        assertThat(put(created.url(), created.contentType(), FILE).statusCode()).isEqualTo(200);
        assertThat(send(HttpRequest.newBuilder(URI.create(created.url())).GET()).statusCode()).isEqualTo(403);
        assertThat(put(otherObject, created.contentType(), FILE).statusCode()).isEqualTo(403);
    }

    @Test
    void shouldRejectUploadWhenContentTypeOrSizeDiffers() throws Exception {
        var created = createVideo("ferias.mp4", FILE.length);

        assertThat(put(created.url(), "application/pdf", FILE).statusCode()).isEqualTo(403);
        assertThat(put(created.url(), created.contentType(), new byte[FILE.length + 1]).statusCode()).isEqualTo(403);
    }

    @Test
    void shouldAllowUploadFromFrontendOrigin() throws Exception {
        var created = createVideo("ferias.mp4", FILE.length);

        var allowed = preflight(created.url(), "http://localhost:5173");
        var refused = preflight(created.url(), "http://example.com");

        assertThat(allowed.statusCode()).isEqualTo(200);
        assertThat(allowed.headers().firstValue("Access-Control-Allow-Origin")).hasValue("http://localhost:5173");
        assertThat(refused.headers().firstValue("Access-Control-Allow-Origin")).isEmpty();
    }

    @Test
    void shouldNotLeakUrlToDatabaseNorLogs(CapturedOutput output) throws Exception {
        var created = createVideo("ferias.mp4", 10);

        var row = jdbcTemplate.queryForObject(
                "SELECT to_jsonb(v)::text FROM videos v WHERE id = ?", String.class, created.id());

        assertThat(created.url()).contains("X-Amz-Signature");
        assertThat(row).contains("ferias.mp4").doesNotContain("X-Amz-Signature");
        assertThat(output.getAll()).contains("PresignedUpload[method=PUT").doesNotContain("X-Amz-Signature");
    }

    @Test
    void shouldDocumentEndpointInOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/videos'].post.requestBody").exists())
                .andExpect(jsonPath("$.paths['/api/v1/videos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/videos'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/videos'].post.responses['500']").exists());
    }

    private record Created(UUID id, String url, String contentType, Instant expiresAt) {}

    private Created createVideo(String filename, long sizeBytes) throws Exception {
        var json = create(body(filename, sizeBytes))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Map<String, Object> video = JsonPath.read(json, "$");
        Map<String, Object> upload = JsonPath.read(json, "$.upload");
        Map<String, String> headers = JsonPath.read(json, "$.upload.headers");
        return new Created(UUID.fromString((String) video.get("id")), (String) upload.get("url"),
                headers.get("Content-Type"), Instant.parse((String) upload.get("expiresAt")));
    }

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/api/v1/videos").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String body(String filename, long sizeBytes) {
        return "{\"originalFilename\": \"%s\", \"sizeBytes\": %d}".formatted(filename, sizeBytes);
    }

    private static HttpResponse<String> put(String url, String contentType, byte[] content) throws Exception {
        return send(HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", contentType)
                .PUT(BodyPublishers.ofByteArray(content)));
    }

    private static HttpResponse<String> preflight(String url, String origin) throws Exception {
        return send(HttpRequest.newBuilder(URI.create(url))
                .header("Origin", origin)
                .header("Access-Control-Request-Method", "PUT")
                .header("Access-Control-Request-Headers", "content-type")
                .method("OPTIONS", BodyPublishers.noBody()));
    }

    private static HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return HTTP.send(request.build(), BodyHandlers.ofString());
    }
}
