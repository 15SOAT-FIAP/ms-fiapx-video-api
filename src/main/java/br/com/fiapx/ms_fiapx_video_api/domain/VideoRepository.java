package br.com.fiapx.ms_fiapx_video_api.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface VideoRepository {

    Video save(Video video);

    Optional<Video> findById(UUID id);

    Optional<Video> lockById(UUID id);

    Page<Video> findByUserId(String userId, Pageable pageable);
}
