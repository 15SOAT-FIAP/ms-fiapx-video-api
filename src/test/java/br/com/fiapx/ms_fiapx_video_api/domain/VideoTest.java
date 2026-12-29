package br.com.fiapx.ms_fiapx_video_api.domain;

import br.com.fiapx.ms_fiapx_video_api.domain.exception.InvalidVideoDataException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.CREATED_AT;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.FILENAME;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.RESULT_FILE_KEY;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.UPDATED_AT;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_EMAIL;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_ID;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.newVideo;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.videoWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VideoTest {

    @Nested
    class CreateVideo {

        @Test
        void shouldCreateVideoAwaitingUploadWhenDataIsValid() {
            var video = Video.create(USER_ID, USER_EMAIL, FILENAME);

            assertThat(video.getId()).isNotNull();
            assertThat(video.getUserId()).isEqualTo(USER_ID);
            assertThat(video.getUserEmail()).isEqualTo(USER_EMAIL);
            assertThat(video.getOriginalFilename()).isEqualTo(FILENAME);
            assertThat(video.getStatus()).isEqualTo(VideoStatus.AWAITING_UPLOAD);
            assertThat(video.getOriginalFileKey()).isNotBlank();
            assertThat(video.getResultFileKey()).isNull();
            assertThat(video.getCreatedAt()).isNotNull().isEqualTo(video.getUpdatedAt());
        }

        @Test
        void shouldGenerateUniqueOriginalFileKeyFromId() {
            var first = newVideo();
            var second = newVideo();

            assertThat(first.getOriginalFileKey()).isEqualTo("videos/" + first.getId() + "/original");
            assertThat(second.getOriginalFileKey()).isEqualTo("videos/" + second.getId() + "/original");
            assertThat(first.getOriginalFileKey()).isNotEqualTo(second.getOriginalFileKey());
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   "})
        void shouldThrowWhenRequiredDataIsNullOrBlank(String value) {
            assertThatThrownBy(() -> Video.create(value, USER_EMAIL, FILENAME))
                    .isInstanceOf(InvalidVideoDataException.class);
            assertThatThrownBy(() -> Video.create(USER_ID, value, FILENAME))
                    .isInstanceOf(InvalidVideoDataException.class);
            assertThatThrownBy(() -> Video.create(USER_ID, USER_EMAIL, value))
                    .isInstanceOf(InvalidVideoDataException.class);
        }

        @Test
        void shouldThrowWhenFilenameHas256Characters() {
            var filename = "a".repeat(256);

            assertThatThrownBy(() -> Video.create(USER_ID, USER_EMAIL, filename))
                    .isInstanceOf(InvalidVideoDataException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"a\0.mp4", "a\n.mp4", "a\u007F.mp4"})
        void shouldThrowWhenFilenameHasControlCharacters(String filename) {
            assertThatThrownBy(() -> Video.create(USER_ID, USER_EMAIL, filename))
                    .isInstanceOf(InvalidVideoDataException.class)
                    .hasMessageContaining("caracteres de controle");
        }

        @Test
        void shouldCreateVideoWhenFilenameHas255Characters() {
            var filename = "a".repeat(255);

            var video = Video.create(USER_ID, USER_EMAIL, filename);

            assertThat(video.getOriginalFilename()).isEqualTo(filename);
        }

        @Test
        void shouldTruncateTimestampsToMicroseconds() {
            var video = newVideo();

            assertThat(video.getCreatedAt()).isEqualTo(video.getCreatedAt().truncatedTo(ChronoUnit.MICROS));
            assertThat(video.getUpdatedAt()).isEqualTo(video.getUpdatedAt().truncatedTo(ChronoUnit.MICROS));
        }
    }

    @Nested
    class ReconstructVideo {

        @Test
        void shouldRestoreAllFieldsWhenReconstructed() {
            var id = UUID.randomUUID();

            var video = Video.reconstruct(id, USER_ID, USER_EMAIL, FILENAME, VideoStatus.COMPLETED,
                    "videos/abc/original", RESULT_FILE_KEY, CREATED_AT, UPDATED_AT);

            assertThat(video.getId()).isEqualTo(id);
            assertThat(video.getUserId()).isEqualTo(USER_ID);
            assertThat(video.getUserEmail()).isEqualTo(USER_EMAIL);
            assertThat(video.getOriginalFilename()).isEqualTo(FILENAME);
            assertThat(video.getStatus()).isEqualTo(VideoStatus.COMPLETED);
            assertThat(video.getOriginalFileKey()).isEqualTo("videos/abc/original");
            assertThat(video.getResultFileKey()).isEqualTo(RESULT_FILE_KEY);
            assertThat(video.getCreatedAt()).isEqualTo(CREATED_AT);
            assertThat(video.getUpdatedAt()).isEqualTo(UPDATED_AT);
        }
    }

    @Nested
    class ChangeStatus {

        @ParameterizedTest
        @CsvSource({
                "AWAITING_UPLOAD, PROCESSING, true",
                "AWAITING_UPLOAD, COMPLETED, true",
                "AWAITING_UPLOAD, FAILED, true",
                "PROCESSING, PROCESSING, false",
                "PROCESSING, COMPLETED, true",
                "PROCESSING, FAILED, true",
                "COMPLETED, PROCESSING, false",
                "COMPLETED, COMPLETED, false",
                "COMPLETED, FAILED, false",
                "FAILED, PROCESSING, false",
                "FAILED, COMPLETED, false",
                "FAILED, FAILED, false"
        })
        void shouldFollowTransitionTableWhenChangingStatus(VideoStatus current, VideoStatus next, boolean applied) {
            var video = videoWithStatus(current);

            var result = switch (next) {
                case PROCESSING -> video.startProcessing();
                case COMPLETED -> video.complete(RESULT_FILE_KEY);
                case FAILED -> video.fail();
                case AWAITING_UPLOAD -> throw new IllegalArgumentException("Nenhuma mudança leva a " + next);
            };

            assertThat(result).isEqualTo(applied);
            assertThat(video.getStatus()).isEqualTo(applied ? next : current);
        }

        @Test
        void shouldAcceptResultWhenItArrivesBeforeProcessingNotice() {
            assertThat(videoWithStatus(VideoStatus.AWAITING_UPLOAD).complete(RESULT_FILE_KEY)).isTrue();
            assertThat(videoWithStatus(VideoStatus.AWAITING_UPLOAD).fail()).isTrue();
        }

        @Test
        void shouldApplyFirstCompletionAndIgnoreSecond() {
            var video = videoWithStatus(VideoStatus.PROCESSING);

            assertThat(video.complete(RESULT_FILE_KEY)).isTrue();
            assertThat(video.complete("videos/abc/other.zip")).isFalse();
            assertThat(video.getStatus()).isEqualTo(VideoStatus.COMPLETED);
            assertThat(video.getResultFileKey()).isEqualTo(RESULT_FILE_KEY);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   "})
        void shouldThrowAndKeepStatusWhenResultFileKeyIsNullOrBlank(String resultFileKey) {
            var video = videoWithStatus(VideoStatus.PROCESSING);

            assertThatThrownBy(() -> video.complete(resultFileKey))
                    .isInstanceOf(InvalidVideoDataException.class);

            assertThat(video.getStatus()).isEqualTo(VideoStatus.PROCESSING);
            assertThat(video.getResultFileKey()).isNull();
            assertThat(video.getUpdatedAt()).isEqualTo(UPDATED_AT);
        }

        @Test
        void shouldIgnoreCompletionWithoutResultFileKeyWhenStatusIsFinal() {
            var video = videoWithStatus(VideoStatus.FAILED);

            assertThat(video.complete(null)).isFalse();
            assertThat(video.getStatus()).isEqualTo(VideoStatus.FAILED);
        }

        @Test
        void shouldKeepVideoUnchangedWhenFailingCompletedVideo() {
            var video = videoWithStatus(VideoStatus.COMPLETED);
            var resultFileKey = video.getResultFileKey();

            assertThat(video.fail()).isFalse();
            assertThat(video.getStatus()).isEqualTo(VideoStatus.COMPLETED);
            assertThat(video.getResultFileKey()).isNotNull().isEqualTo(resultFileKey);
            assertThat(video.getUpdatedAt()).isEqualTo(UPDATED_AT);
        }

        @Test
        void shouldUpdateOnlyUpdatedAtWhenProcessingStarts() {
            var video = videoWithStatus(VideoStatus.AWAITING_UPLOAD);

            assertThat(video.startProcessing()).isTrue();
            assertThat(video.getUpdatedAt()).isAfter(UPDATED_AT);
            assertThat(video.getUpdatedAt()).isEqualTo(video.getUpdatedAt().truncatedTo(ChronoUnit.MICROS));
            assertThat(video.getCreatedAt()).isEqualTo(CREATED_AT);
        }
    }
}
