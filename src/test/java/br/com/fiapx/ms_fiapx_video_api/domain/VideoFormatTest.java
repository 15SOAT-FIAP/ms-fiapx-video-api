package br.com.fiapx.ms_fiapx_video_api.domain;

import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VideoFormatTest {

    @ParameterizedTest
    @CsvSource({
            "a.mp4, video/mp4",
            "a.MOV, video/quicktime",
            "a.avi, video/x-msvideo",
            "a.mkv, video/x-matroska",
            "minhas.ferias.mp4, video/mp4"
    })
    void shouldReturnContentTypeWhenExtensionIsAccepted(String filename, String contentType) {
        assertThat(VideoFormat.fromFilename(filename).getContentType()).isEqualTo(contentType);
    }

    @ParameterizedTest
    @ValueSource(strings = {"a.pdf", "video", "video.", "mp4", "a.mp4.exe"})
    void shouldThrowListingAcceptedFormatsWhenExtensionIsNotAccepted(String filename) {
        assertThatThrownBy(() -> VideoFormat.fromFilename(filename))
                .isInstanceOf(InvalidVideoDataException.class)
                .hasMessageContaining("MP4, MOV, AVI, MKV");
    }
}
