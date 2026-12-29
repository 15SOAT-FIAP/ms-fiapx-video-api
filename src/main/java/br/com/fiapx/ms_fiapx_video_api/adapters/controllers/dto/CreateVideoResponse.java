package br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto;

import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStatus;

import java.time.Instant;
import java.util.UUID;

public record CreateVideoResponse(
        UUID id,
        String originalFilename,
        VideoStatus status,
        Instant createdAt,
        PresignedUpload upload
) {}
