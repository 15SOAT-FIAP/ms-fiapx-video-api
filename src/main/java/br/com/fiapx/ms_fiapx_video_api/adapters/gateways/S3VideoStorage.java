package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import java.time.Duration;
import java.util.Map;

@Component
public class S3VideoStorage implements VideoStorage {

    private final S3Presigner presigner;
    private final String bucket;
    private final Duration expiration;

    public S3VideoStorage(S3Presigner presigner,
                          @Value("${fiapx.storage.bucket}") String bucket,
                          @Value("${fiapx.upload.url-expiration}") Duration expiration) {
        this.presigner = presigner;
        this.bucket = bucket;
        this.expiration = expiration;
    }

    @Override
    public PresignedUpload presignUpload(String fileKey, String contentType, long sizeBytes) {
        PresignedPutObjectRequest presigned = presigner.presignPutObject(presign -> presign
                .signatureDuration(expiration)
                .putObjectRequest(put -> put
                        .bucket(bucket)
                        .key(fileKey)
                        .contentType(contentType)
                        .contentLength(sizeBytes)));

        // Host e Content-Length também são assinados, mas é o navegador que os preenche
        return new PresignedUpload(presigned.url().toString(), presigned.httpRequest().method().name(),
                Map.of(HttpHeaders.CONTENT_TYPE, contentType), presigned.expiration());
    }
}
