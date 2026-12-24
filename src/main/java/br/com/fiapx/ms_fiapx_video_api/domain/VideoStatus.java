package br.com.fiapx.ms_fiapx_video_api.domain;

public enum VideoStatus {
    AWAITING_UPLOAD,
    PROCESSING,
    COMPLETED,
    FAILED;

    public boolean canTransitionTo(VideoStatus next) {
        return switch (this) {
            case AWAITING_UPLOAD -> next != AWAITING_UPLOAD;
            case PROCESSING -> next == COMPLETED || next == FAILED;
            case COMPLETED, FAILED -> false;
        };
    }
}
