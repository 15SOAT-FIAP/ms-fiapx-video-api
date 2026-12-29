package br.com.fiapx.ms_fiapx_video_api.adapters.presenters;

import br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto.CreateVideoResponse;
import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase.CreatedVideo;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CreateVideoPresenter {

    public static CreateVideoResponse present(CreatedVideo created) {
        Video video = created.video();
        return new CreateVideoResponse(
                video.getId(),
                video.getOriginalFilename(),
                video.getStatus(),
                video.getCreatedAt(),
                created.upload()
        );
    }
}
