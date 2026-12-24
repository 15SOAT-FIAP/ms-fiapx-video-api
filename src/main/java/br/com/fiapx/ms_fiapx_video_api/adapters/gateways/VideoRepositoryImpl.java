package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class VideoRepositoryImpl implements VideoRepository {

    private final JpaVideoRepository jpa;

    @Override
    public Video save(Video video) {
        return VideoMapper.toDomain(jpa.save(VideoMapper.toEntity(video)));
    }

    @Override
    public Optional<Video> findById(UUID id) {
        return jpa.findById(id).map(VideoMapper::toDomain);
    }

    @Override
    public Optional<Video> lockById(UUID id) {
        return jpa.lockById(id).map(VideoMapper::toDomain);
    }

    @Override
    public Page<Video> findByUserId(String userId, Pageable pageable) {
        return jpa.findByUserIdOrderByCreatedAtDescIdDesc(userId, pageable).map(VideoMapper::toDomain);
    }
}
