package br.com.fiapx.ms_fiapx_video_api.domain;

import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.stream.Collectors;

@Getter
@RequiredArgsConstructor
public enum VideoFormat {
    MP4("video/mp4"),
    MOV("video/quicktime"),
    AVI("video/x-msvideo"),
    MKV("video/x-matroska");

    private final String contentType;

    public static VideoFormat fromFilename(String filename) {
        int lastDot = filename.lastIndexOf('.');
        String extension = lastDot < 0 ? "" : filename.substring(lastDot + 1);

        return Arrays.stream(values())
                .filter(format -> format.name().equalsIgnoreCase(extension))
                .findFirst()
                .orElseThrow(() -> new InvalidVideoDataException(
                        "Formato de vídeo não aceito. Formatos aceitos: " + acceptedFormats()));
    }

    private static String acceptedFormats() {
        return Arrays.stream(values()).map(VideoFormat::name).collect(Collectors.joining(", "));
    }
}
