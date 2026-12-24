package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class VideoMapper {

    public static Video toDomain(VideoEntity entity) {
        return Video.reconstruct(
                entity.getId(),
                entity.getUserId(),
                entity.getUserEmail(),
                entity.getOriginalFilename(),
                entity.getStatus(),
                entity.getOriginalFileKey(),
                entity.getResultFileKey(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static VideoEntity toEntity(Video video) {
        return VideoEntity.builder()
                .id(video.getId())
                .userId(video.getUserId())
                .userEmail(video.getUserEmail())
                .originalFilename(video.getOriginalFilename())
                .status(video.getStatus())
                .originalFileKey(video.getOriginalFileKey())
                .resultFileKey(video.getResultFileKey())
                .createdAt(video.getCreatedAt())
                .updatedAt(video.getUpdatedAt())
                .build();
    }
}
