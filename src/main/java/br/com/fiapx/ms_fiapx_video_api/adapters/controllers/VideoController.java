package br.com.fiapx.ms_fiapx_video_api.adapters.controllers;

import br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto.CreateVideoRequest;
import br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto.CreateVideoResponse;
import br.com.fiapx.ms_fiapx_video_api.adapters.presenters.CreateVideoPresenter;
import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase;
import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase.CreateVideoCommand;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/videos")
public class VideoController implements VideoApi {

    private final CreateVideoUseCase createVideoUseCase;
    private final String provisionalUserId;
    private final String provisionalUserEmail;

    public VideoController(CreateVideoUseCase createVideoUseCase,
                           @Value("${fiapx.provisional-user.id}") String provisionalUserId,
                           @Value("${fiapx.provisional-user.email}") String provisionalUserEmail) {
        this.createVideoUseCase = createVideoUseCase;
        this.provisionalUserId = provisionalUserId;
        this.provisionalUserEmail = provisionalUserEmail;
    }

    @Override
    public ResponseEntity<CreateVideoResponse> create(CreateVideoRequest request) {
        var created = createVideoUseCase.execute(new CreateVideoCommand(
                provisionalUserId, provisionalUserEmail, request.originalFilename(), request.sizeBytes()));
        return ResponseEntity.status(HttpStatus.CREATED).body(CreateVideoPresenter.present(created));
    }
}
