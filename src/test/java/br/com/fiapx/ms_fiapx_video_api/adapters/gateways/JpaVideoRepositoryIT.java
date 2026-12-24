package br.com.fiapx.ms_fiapx_video_api.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_api.PostgresDataJpaTest;
import br.com.fiapx.ms_fiapx_video_api.domain.Video;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoRepository;
import br.com.fiapx.ms_fiapx_video_api.domain.VideoStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.CREATED_AT;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.RESULT_FILE_KEY;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.USER_ID;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.newVideo;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.videoOwnedBy;
import static br.com.fiapx.ms_fiapx_video_api.fixtures.VideoFixture.videoWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@PostgresDataJpaTest
class JpaVideoRepositoryIT {

    @Autowired
    private VideoRepository repository;

    @Autowired
    private JpaVideoRepository jpa;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldFindSavedVideoWithSameValues() {
        var video = newVideo();

        saveAndClear(video);

        assertThat(repository.findById(video.getId()))
                .hasValueSatisfying(found -> assertThat(found).usingRecursiveComparison().isEqualTo(video));
    }

    @Test
    void shouldUpdateExistingVideoWithoutCreatingAnother() {
        var video = newVideo();
        saveAndClear(video);

        var saved = repository.findById(video.getId()).orElseThrow();
        saved.complete(RESULT_FILE_KEY);
        saveAndClear(saved);

        var found = repository.findById(video.getId()).orElseThrow();
        assertThat(found.getStatus()).isEqualTo(VideoStatus.COMPLETED);
        assertThat(found.getResultFileKey()).isEqualTo(RESULT_FILE_KEY);
        assertThat(jpa.count()).isEqualTo(1);
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertThat(repository.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void shouldReturnOnlyVideosOfUserFromNewestToOldest() {
        var oldest = videoOwnedBy(USER_ID, CREATED_AT);
        var newest = videoOwnedBy(USER_ID, CREATED_AT.plus(2, ChronoUnit.DAYS));
        var middle = videoOwnedBy(USER_ID, CREATED_AT.plus(1, ChronoUnit.DAYS));
        saveAndClear(oldest, newest, middle, videoOwnedBy("other-user", CREATED_AT));

        var page = repository.findByUserId(USER_ID, PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Video::getId)
                .containsExactly(newest.getId(), middle.getId(), oldest.getId());
    }

    @Test
    void shouldReturnEmptyPageWhenUserHasNoVideos() {
        var page = repository.findByUserId("user-without-videos", PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    @Test
    void shouldReturnRequestedPageAndTotal() {
        List<Video> fromNewestToOldest = new ArrayList<>();
        for (int age = 0; age < 5; age++) {
            fromNewestToOldest.add(videoOwnedBy(USER_ID, CREATED_AT.minus(age, ChronoUnit.DAYS)));
        }
        saveAndClear(fromNewestToOldest.toArray(Video[]::new));

        var page = repository.findByUserId(USER_ID, PageRequest.of(1, 2));

        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getContent()).extracting(Video::getId)
                .containsExactly(fromNewestToOldest.get(2).getId(), fromNewestToOldest.get(3).getId());
    }

    @Test
    void shouldNotRepeatVideosBetweenPagesWhenDatesAreEqual() {
        var videos = Stream.generate(() -> videoOwnedBy(USER_ID, CREATED_AT)).limit(5).toArray(Video[]::new);
        saveAndClear(videos);
        var idsFromHighestToLowest = Stream.of(videos).map(Video::getId)
                .sorted(Comparator.comparing(UUID::toString).reversed())
                .toList();

        var idsByPage = IntStream.range(0, 5)
                .mapToObj(page -> repository.findByUserId(USER_ID, PageRequest.of(page, 1)))
                .flatMap(Page::stream)
                .map(Video::getId)
                .toList();

        assertThat(idsByPage).isEqualTo(idsFromHighestToLowest);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldApplyOnlyOneFinalStatusWhenTransactionsAreConcurrent() {
        var id = repository.save(videoWithStatus(VideoStatus.PROCESSING)).getId();
        var transaction = new TransactionTemplate(transactionManager);
        var firstHasRead = new CountDownLatch(1);
        var secondIsBlocked = new CountDownLatch(1);

        var completion = CompletableFuture.supplyAsync(() -> transaction.execute(status -> {
            var video = repository.lockById(id).orElseThrow();
            firstHasRead.countDown();
            awaitLatch(secondIsBlocked);
            var applied = video.complete(RESULT_FILE_KEY);
            repository.save(video);
            return applied;
        }));
        var failure = CompletableFuture.supplyAsync(() -> transaction.execute(status -> {
            awaitLatch(firstHasRead);
            var video = repository.lockById(id).orElseThrow();
            var applied = video.fail();
            if (applied) {
                repository.save(video);
            }
            return applied;
        }));

        try {
            await().atMost(Duration.ofSeconds(5)).until(this::hasTransactionWaitingForLock);
            secondIsBlocked.countDown();

            assertThat(completion.join()).isTrue();
            assertThat(failure.join()).isFalse();
            assertThat(repository.findById(id).orElseThrow().getStatus()).isEqualTo(VideoStatus.COMPLETED);
        } finally {
            secondIsBlocked.countDown();
            CompletableFuture.allOf(completion, failure).exceptionally(error -> null).join();
            jpa.deleteAll();
        }
    }

    private boolean hasTransactionWaitingForLock() {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM pg_locks WHERE NOT granted)", Boolean.class));
    }

    private void saveAndClear(Video... videos) {
        for (Video video : videos) {
            repository.save(video);
        }
        entityManager.flush();
        entityManager.clear();
    }

    private static void awaitLatch(CountDownLatch latch) {
        try {
            assertThat(latch.await(10, TimeUnit.SECONDS)).isTrue();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
