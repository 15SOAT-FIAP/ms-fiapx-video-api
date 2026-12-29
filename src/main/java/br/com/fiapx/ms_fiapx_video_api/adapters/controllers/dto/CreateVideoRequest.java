package br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto;

public record CreateVideoRequest(
        String originalFilename,
        Long sizeBytes
) {}
