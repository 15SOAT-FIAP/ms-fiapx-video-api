CREATE TABLE videos (
    id                UUID         PRIMARY KEY,
    user_id           TEXT         NOT NULL,
    user_email        TEXT         NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    status            TEXT         NOT NULL,
    original_file_key TEXT         NOT NULL,
    result_file_key   TEXT,
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ck_videos_status
        CHECK (status IN ('AWAITING_UPLOAD', 'PROCESSING', 'COMPLETED', 'FAILED')),
    CONSTRAINT uq_videos_original_file_key
        UNIQUE (original_file_key),
    CONSTRAINT ck_videos_result_file_key
        CHECK ((status = 'COMPLETED') = (result_file_key IS NOT NULL))
);

CREATE INDEX idx_videos_user_id_created_at ON videos (user_id, created_at DESC);
