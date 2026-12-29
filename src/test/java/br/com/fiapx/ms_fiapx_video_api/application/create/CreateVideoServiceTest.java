package br.com.fiapx.ms_fiapx_video_api.application.create;

import br.com.fiapx.ms_fiapx_video_api.application.create.CreateVideoUseCase.CreateVideoCommand;
import br.com.fiapx.ms_fiapx_video_api.domain.PresignedUpload;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoRepository;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStatus;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStorage;
import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.unit.DataSize;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Stream;

import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.FILENAME;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_EMAIL;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateVideoServiceTest {

    private static final long LIMIT = 524_288_000L;
    private static final PresignedUpload UPLOAD = new PresignedUpload("https://s3/upload", "PUT",
            Map.of("Content-Type", "video/mp4"), Instant.parse("2026-01-10T08:00:00Z"));

    @Mock
    private VideoRepository repository;

    @Mock
    private VideoStorage storage;

    @Test
    void shouldSaveVideoAwaitingUploadAndReturnUploadWhenDataIsValid() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(storage.presignUpload(anyString(), anyString(), anyLong())).thenReturn(UPLOAD);

        var created = service(DataSize.ofMegabytes(500)).execute(command(FILENAME, 1_048_576L));

        var saved = ArgumentCaptor.forClass(Video.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getValue().getUserEmail()).isEqualTo(USER_EMAIL);
        assertThat(saved.getValue().getOriginalFilename()).isEqualTo(FILENAME);
        assertThat(saved.getValue().getStatus()).isEqualTo(VideoStatus.AWAITING_UPLOAD);
        verify(storage).presignUpload(saved.getValue().getOriginalFileKey(), "video/mp4", 1_048_576L);
        assertThat(created.video().getId()).isEqualTo(saved.getValue().getId());
        assertThat(created.upload()).isEqualTo(UPLOAD);
    }

    @ParameterizedTest
    @NullSource
    @MethodSource("invalidFilenames")
    void shouldThrowAndNotSaveWhenFilenameIsInvalid(String filename) {
        var service = service(DataSize.ofMegabytes(500));

        assertThatThrownBy(() -> service.execute(command(filename, 1L)))
                .isInstanceOf(InvalidVideoDataException.class);

        verifyNoInteractions(repository, storage);
    }

    static Stream<String> invalidFilenames() {
        return Stream.of("", "   ", "a".repeat(252) + ".mp4", "a.pdf");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1, LIMIT + 1})
    void shouldThrowAndNotSaveWhenSizeIsInvalid(Long sizeBytes) {
        var service = service(DataSize.ofMegabytes(500));

        assertThatThrownBy(() -> service.execute(command(FILENAME, sizeBytes)))
                .isInstanceOf(InvalidVideoDataException.class)
                .hasMessageContaining("500 MB");

        verifyNoInteractions(repository, storage);
    }

    @Test
    void shouldAcceptSizeEqualToLimit() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(storage.presignUpload(anyString(), anyString(), anyLong())).thenReturn(UPLOAD);

        var created = service(DataSize.ofMegabytes(500)).execute(command(FILENAME, LIMIT));

        assertThat(created.upload()).isEqualTo(UPLOAD);
    }

    @Test
    void shouldCiteConfiguredLimitWhenSizeExceedsIt() {
        var service = service(DataSize.ofMegabytes(10));
        var elevenMegabytes = DataSize.ofMegabytes(11).toBytes();

        assertThatThrownBy(() -> service.execute(command(FILENAME, elevenMegabytes)))
                .isInstanceOf(InvalidVideoDataException.class)
                .hasMessageContaining("10 MB");
    }

    @Test
    void shouldNotRequestUrlWhenSaveFails() {
        var failure = new IllegalStateException("banco fora do ar");
        when(repository.save(any())).thenThrow(failure);
        var service = service(DataSize.ofMegabytes(500));

        assertThatThrownBy(() -> service.execute(command(FILENAME, 1L))).isSameAs(failure);

        verifyNoInteractions(storage);
    }

    private CreateVideoService service(DataSize maxSize) {
        return new CreateVideoService(repository, storage, maxSize);
    }

    private static CreateVideoCommand command(String filename, Long sizeBytes) {
        return new CreateVideoCommand(USER_ID, USER_EMAIL, filename, sizeBytes);
    }
}
