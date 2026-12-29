package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.PostgresDataJpaTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.CREATED_AT;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.FILENAME;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.RESULT_FILE_KEY;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.UPDATED_AT;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_EMAIL;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@PostgresDataJpaTest
class VideosTableIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateVideosTableWithAllColumns() {
        var columns = jdbcTemplate.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_name = 'videos'", String.class);

        assertThat(columns).containsExactlyInAnyOrder("id", "user_id", "user_email", "original_filename",
                "status", "original_file_key", "result_file_key", "created_at", "updated_at");
    }

    @Test
    void shouldAcceptValidRow() {
        assertThat(insert(validRow())).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"id", "user_id", "user_email", "original_filename", "status",
            "original_file_key", "created_at", "updated_at"})
    void shouldRejectNullInRequiredColumn(String column) {
        var row = validRow();
        row.put(column, null);

        assertRejected(row, "null value in column \"" + column + "\"");
    }

    @Test
    void shouldRejectUnknownStatus() {
        var row = validRow();
        row.put("status", "UNKNOWN");

        assertRejected(row, "ck_videos_status");
    }

    @Test
    void shouldRejectDuplicatedOriginalFileKey() {
        var first = validRow();
        var second = validRow();
        second.put("original_file_key", first.get("original_file_key"));
        insert(first);

        assertRejected(second, "uq_videos_original_file_key");
    }

    @Test
    void shouldRejectCompletedWithoutResultFileKey() {
        var row = validRow();
        row.put("status", "COMPLETED");

        assertRejected(row, "ck_videos_result_file_key");
    }

    @ParameterizedTest
    @ValueSource(strings = {"AWAITING_UPLOAD", "PROCESSING", "FAILED"})
    void shouldRejectResultFileKeyWhenStatusIsNotCompleted(String status) {
        var row = validRow();
        row.put("status", status);
        row.put("result_file_key", RESULT_FILE_KEY);

        assertRejected(row, "ck_videos_result_file_key");
    }

    private void assertRejected(Map<String, Object> row, String reason) {
        assertThatThrownBy(() -> insert(row))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(reason);
    }

    private int insert(Map<String, Object> row) {
        var columns = String.join(", ", row.keySet());
        var placeholders = String.join(", ", Collections.nCopies(row.size(), "?"));
        return jdbcTemplate.update("INSERT INTO videos (" + columns + ") VALUES (" + placeholders + ")",
                row.values().toArray());
    }

    private static Map<String, Object> validRow() {
        var id = UUID.randomUUID();
        var row = new LinkedHashMap<String, Object>();
        row.put("id", id);
        row.put("user_id", USER_ID);
        row.put("user_email", USER_EMAIL);
        row.put("original_filename", FILENAME);
        row.put("status", "AWAITING_UPLOAD");
        row.put("original_file_key", "videos/" + id + "/original");
        row.put("result_file_key", null);
        row.put("created_at", CREATED_AT.atOffset(ZoneOffset.UTC));
        row.put("updated_at", UPDATED_AT.atOffset(ZoneOffset.UTC));
        return row;
    }
}
