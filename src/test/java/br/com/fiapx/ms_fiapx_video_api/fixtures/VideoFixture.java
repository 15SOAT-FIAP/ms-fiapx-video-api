package br.com.fiapx.ms_fiapx_video_api.fixtures;

import br.com.fiapx.ms_fiapx_video_api.adapters.gateways.VideoEntity;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStatus;

import java.time.Instant;
import java.util.UUID;

public final class VideoFixture {

    public static final String USER_ID = "cognito-sub";
    public static final String USER_EMAIL = "cliente@example.com";
    public static final String FILENAME = "ferias.mp4";
    public static final String RESULT_FILE_KEY = "videos/abc/result.zip";
    public static final Instant CREATED_AT = Instant.parse("2026-01-10T08:00:00Z");
    public static final Instant UPDATED_AT = Instant.parse("2026-01-10T09:00:00Z");

    private VideoFixture() {
    }

    public static Video newVideo() {
        return Video.create(USER_ID, USER_EMAIL, FILENAME);
    }

    public static Video videoWithStatus(VideoStatus status) {
        UUID id = UUID.randomUUID();
        return Video.reconstruct(id, USER_ID, USER_EMAIL, FILENAME, status,
                originalFileKey(id), resultFileKey(id, status), CREATED_AT, UPDATED_AT);
    }

    public static Video videoOwnedBy(String userId, Instant createdAt) {
        UUID id = UUID.randomUUID();
        return Video.reconstruct(id, userId, USER_EMAIL, FILENAME, VideoStatus.AWAITING_UPLOAD,
                originalFileKey(id), null, createdAt, createdAt);
    }

    public static VideoEntity entityWithStatus(VideoStatus status) {
        UUID id = UUID.randomUUID();
        return VideoEntity.builder()
                .id(id)
                .userId(USER_ID)
                .userEmail(USER_EMAIL)
                .originalFilename(FILENAME)
                .status(status)
                .originalFileKey(originalFileKey(id))
                .resultFileKey(resultFileKey(id, status))
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();
    }

    private static String originalFileKey(UUID id) {
        return "videos/" + id + "/original";
    }

    private static String resultFileKey(UUID id, VideoStatus status) {
        return status == VideoStatus.COMPLETED ? "videos/" + id + "/result.zip" : null;
    }
}
