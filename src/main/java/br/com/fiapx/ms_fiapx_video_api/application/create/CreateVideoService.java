package br.com.fiapx.ms_fiapx_video_api.application.create;

import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoFormat;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoRepository;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStorage;
import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataSize;

@Service
@Transactional
public class CreateVideoService implements CreateVideoUseCase {

    private final VideoRepository repository;
    private final VideoStorage storage;
    private final DataSize maxSize;

    public CreateVideoService(VideoRepository repository,
                              VideoStorage storage,
                              @Value("${fiapx.upload.max-size}") DataSize maxSize) {
        this.repository = repository;
        this.storage = storage;
        this.maxSize = maxSize;
    }

    @Override
    public CreatedVideo execute(CreateVideoCommand cmd) {
        Video video = Video.create(cmd.userId(), cmd.userEmail(), cmd.originalFilename());
        VideoFormat format = VideoFormat.fromFilename(cmd.originalFilename());
        requireAcceptedSize(cmd.sizeBytes());

        Video saved = repository.save(video);
        PresignedUpload upload = storage.presignUpload(
                saved.getOriginalFileKey(), format.getContentType(), cmd.sizeBytes());
        return new CreatedVideo(saved, upload);
    }

    private void requireAcceptedSize(Long sizeBytes) {
        if (sizeBytes == null || sizeBytes <= 0 || sizeBytes > maxSize.toBytes()) {
            throw new InvalidVideoDataException(
                    "O tamanho do vídeo deve ser informado, maior que zero e de no máximo "
                            + maxSize.toMegabytes() + " MB");
        }
    }
}
