package br.com.fiapx.ms_fiapx_video_api.application.create;

import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;

public interface CreateVideoUseCase {

    CreatedVideo execute(CreateVideoCommand cmd);

    record CreateVideoCommand(
            String userId,
            String userEmail,
            String originalFilename,
            Long sizeBytes
    ) {}

    record CreatedVideo(Video video, PresignedUpload upload) {}
}
