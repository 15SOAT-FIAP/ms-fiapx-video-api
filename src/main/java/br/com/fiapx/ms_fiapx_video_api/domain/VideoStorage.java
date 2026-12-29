package br.com.fiapx.ms_fiapx_video_api.domain;

public interface VideoStorage {

    PresignedUpload presignUpload(String fileKey, String contentType, long sizeBytes);
}
