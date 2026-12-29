package br.com.fiapx.ms_fiapx_video_api.domain;

import java.time.Instant;
import java.util.Map;

public record PresignedUpload(
        String url,
        String method,
        Map<String, String> headers,
        Instant expiresAt
) {

    @Override
    public String toString() {
        return "PresignedUpload[method=" + method + ", headers=" + headers + ", expiresAt=" + expiresAt + "]";
    }
}
