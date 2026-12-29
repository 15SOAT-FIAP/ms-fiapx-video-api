package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStorage;
import io.awspring.cloud.autoconfigure.core.AwsAutoConfiguration;
import io.awspring.cloud.autoconfigure.core.CredentialsProviderAutoConfiguration;
import io.awspring.cloud.autoconfigure.core.RegionProviderAutoConfiguration;
import io.awspring.cloud.autoconfigure.s3.S3AutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class S3VideoStorageTest {

    private static final String FILE_KEY = "videos/abc/original";

    @Test
    void shouldSignPutForGivenKeyContentTypeAndSize() {
        var upload = presign(Duration.ofHours(1));

        assertThat(upload.method()).isEqualTo("PUT");
        assertThat(upload.headers()).isEqualTo(Map.of("Content-Type", "video/mp4"));
        assertThat(URLDecoder.decode(upload.url(), StandardCharsets.UTF_8))
                .contains("/" + FILE_KEY + "?")
                .contains("X-Amz-SignedHeaders=content-length;content-type;host&");
    }

    @Test
    void shouldExpireAfterConfiguredDuration() {
        var upload = presign(Duration.ofMinutes(15));

        assertThat(upload.url()).contains("X-Amz-Expires=900");
        assertThat(upload.expiresAt())
                .isCloseTo(Instant.now().plus(Duration.ofMinutes(15)), within(Duration.ofSeconds(10)));
    }

    @Test
    void shouldUseBucketRegionAndEndpointOfActiveProfile() {
        var runner = new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withInitializer(context -> context.getBeanFactory()
                        .setConversionService(ApplicationConversionService.getSharedInstance()))
                .withConfiguration(AutoConfigurations.of(AwsAutoConfiguration.class,
                        CredentialsProviderAutoConfiguration.class, RegionProviderAutoConfiguration.class,
                        S3AutoConfiguration.class))
                .withUserConfiguration(S3VideoStorage.class);

        runner.withPropertyValues("spring.profiles.active=dev")
                .run(context -> assertThat(presign(context.getBean(VideoStorage.class)).url())
                        .startsWith("http://localhost:4566/fiapx-videos/" + FILE_KEY + "?"));

        runner.withPropertyValues("spring.profiles.active=k8s", "S3_BUCKET=outro-bucket", "AWS_REGION=sa-east-1")
                .withSystemProperties("aws.accessKeyId=fake", "aws.secretAccessKey=fake")
                .run(context -> assertThat(presign(context.getBean(VideoStorage.class)).url())
                        .startsWith("https://outro-bucket.s3.sa-east-1.amazonaws.com/" + FILE_KEY + "?"));
    }

    private static PresignedUpload presign(Duration expiration) {
        try (var presigner = S3Presigner.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("fake", "fake")))
                .build()) {
            return presign(new S3VideoStorage(presigner, "bucket", expiration));
        }
    }

    private static PresignedUpload presign(VideoStorage storage) {
        return storage.presignUpload(FILE_KEY, "video/mp4", 1024);
    }
}
