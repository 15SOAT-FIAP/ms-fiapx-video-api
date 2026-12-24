package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JpaVideoRepository extends JpaRepository<VideoEntity, UUID> {

    Page<VideoEntity> findByUserIdOrderByCreatedAtDescIdDesc(String userId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VideoEntity v where v.id = :id")
    Optional<VideoEntity> lockById(UUID id);
}
