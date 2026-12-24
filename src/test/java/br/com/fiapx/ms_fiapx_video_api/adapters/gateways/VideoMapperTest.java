package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.domain.VideoStatus;
import org.junit.jupiter.api.Test;

import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.entityWithStatus;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.videoWithStatus;
import static org.assertj.core.api.Assertions.assertThat;

class VideoMapperTest {

    @Test
    void shouldMapEntityToDomain() {
        var entity = entityWithStatus(VideoStatus.COMPLETED);

        var video = VideoMapper.toDomain(entity);

        assertThat(video.getId()).isEqualTo(entity.getId());
        assertThat(video.getUserId()).isEqualTo(entity.getUserId());
        assertThat(video.getUserEmail()).isEqualTo(entity.getUserEmail());
        assertThat(video.getOriginalFilename()).isEqualTo(entity.getOriginalFilename());
        assertThat(video.getStatus()).isEqualTo(entity.getStatus());
        assertThat(video.getOriginalFileKey()).isEqualTo(entity.getOriginalFileKey());
        assertThat(video.getResultFileKey()).isEqualTo(entity.getResultFileKey());
        assertThat(video.getCreatedAt()).isEqualTo(entity.getCreatedAt());
        assertThat(video.getUpdatedAt()).isEqualTo(entity.getUpdatedAt());
    }

    @Test
    void shouldMapDomainToEntity() {
        var video = videoWithStatus(VideoStatus.COMPLETED);

        var entity = VideoMapper.toEntity(video);

        assertThat(entity.getId()).isEqualTo(video.getId());
        assertThat(entity.getUserId()).isEqualTo(video.getUserId());
        assertThat(entity.getUserEmail()).isEqualTo(video.getUserEmail());
        assertThat(entity.getOriginalFilename()).isEqualTo(video.getOriginalFilename());
        assertThat(entity.getStatus()).isEqualTo(video.getStatus());
        assertThat(entity.getOriginalFileKey()).isEqualTo(video.getOriginalFileKey());
        assertThat(entity.getResultFileKey()).isEqualTo(video.getResultFileKey());
        assertThat(entity.getCreatedAt()).isEqualTo(video.getCreatedAt());
        assertThat(entity.getUpdatedAt()).isEqualTo(video.getUpdatedAt());
    }
}
