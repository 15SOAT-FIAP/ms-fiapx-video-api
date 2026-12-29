package br.com.fiapx.ms_fiapx_video_api.domain;

import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Video {

    private static final int MAX_FILENAME_LENGTH = 255;

    private UUID id;
    private String userId;
    private String userEmail;
    private String originalFilename;
    private VideoStatus status;
    private String originalFileKey;
    private String resultFileKey;
    private Instant createdAt;
    private Instant updatedAt;

    public static Video create(String userId, String userEmail, String originalFilename) {
        requireNotBlank(userId, "userId");
        requireNotBlank(userEmail, "userEmail");
        requireNotBlank(originalFilename, "originalFilename");
        if (originalFilename.length() > MAX_FILENAME_LENGTH) {
            throw new InvalidVideoDataException(
                    "O campo originalFilename deve ter no máximo " + MAX_FILENAME_LENGTH + " caracteres");
        }
        if (originalFilename.chars().anyMatch(Character::isISOControl)) {
            throw new InvalidVideoDataException("O campo originalFilename não pode ter caracteres de controle");
        }

        UUID id = UUID.randomUUID();
        Instant now = now();
        return reconstruct(id, userId, userEmail, originalFilename, VideoStatus.AWAITING_UPLOAD,
                "videos/" + id + "/original", null, now, now);
    }

    public static Video reconstruct(UUID id, String userId, String userEmail, String originalFilename,
                                    VideoStatus status, String originalFileKey, String resultFileKey,
                                    Instant createdAt, Instant updatedAt) {
        Video video = new Video();
        video.id = id;
        video.userId = userId;
        video.userEmail = userEmail;
        video.originalFilename = originalFilename;
        video.status = status;
        video.originalFileKey = originalFileKey;
        video.resultFileKey = resultFileKey;
        video.createdAt = createdAt;
        video.updatedAt = updatedAt;
        return video;
    }

    public boolean startProcessing() {
        return transitionTo(VideoStatus.PROCESSING);
    }

    public boolean complete(String resultFileKey) {
        if (!status.canTransitionTo(VideoStatus.COMPLETED)) {
            return false;
        }
        requireNotBlank(resultFileKey, "resultFileKey");
        this.resultFileKey = resultFileKey;
        return transitionTo(VideoStatus.COMPLETED);
    }

    public boolean fail() {
        return transitionTo(VideoStatus.FAILED);
    }

    private boolean transitionTo(VideoStatus next) {
        if (!status.canTransitionTo(next)) {
            return false;
        }
        this.status = next;
        this.updatedAt = now();
        return true;
    }

    private static void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidVideoDataException("O campo " + field + " é obrigatório");
        }
    }

    // O PostgreSQL guarda até microssegundos; sem o corte, a data lida seria diferente da salva
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
