package br.com.fiapx.ms_fiapx_video_api.domain.exception;

public class InvalidVideoDataException extends RuntimeException {

    public InvalidVideoDataException(String message) {
        super(message);
    }
}
