package br.com.fiapx.ms_fiapx_video_api.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PresignedUploadTest {

    @Test
    void shouldNotExposeUrlInToString() {
        var upload = new PresignedUpload("https://s3/video?X-Amz-Signature=segredo", "PUT",
                Map.of("Content-Type", "video/mp4"), Instant.parse("2026-01-10T08:00:00Z"));

        assertThat(upload.toString()).doesNotContain("https://s3", "segredo").contains("2026-01-10T08:00:00Z");
    }
}
