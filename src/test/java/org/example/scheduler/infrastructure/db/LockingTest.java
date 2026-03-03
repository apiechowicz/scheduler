package org.example.scheduler.infrastructure.db;

import org.example.scheduler.domain.JobStatus;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class LockingTest {
    // todo tests share a lot of code, helpers could be extracted
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            "postgres:18.3-alpine3.23"
    );

    @BeforeAll
    static void beforeAll() {
        postgres.start();
    }

    @AfterAll
    static void afterAll() {
        postgres.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JobEntityRepository jobEntityRepository;

    @Test
    void shouldCorrectlyHandleConcurrentAccess() {
        // given
        UUID jobId = createPendingJob(0, 1, 1);
        CyclicBarrier executionStartBarrier = new CyclicBarrier(2);
        CyclicBarrier executionEndBarrier = new CyclicBarrier(3);
        AtomicReference<Optional<JobEntity>> thread1Result = new AtomicReference<>();
        AtomicReference<Optional<JobEntity>> thread2Result = new AtomicReference<>();

        // when
        claimJobInNewThread(executionStartBarrier, executionEndBarrier, thread1Result);
        claimJobInNewThread(executionStartBarrier, executionEndBarrier, thread2Result);
        awaitUnchecked(executionEndBarrier);

        // then
        Optional<JobEntity> firstResult = thread1Result.get();
        Optional<JobEntity> secondResult = thread2Result.get();
        if (firstResult.isEmpty()) {
            assertThat(secondResult).isNotEmpty();
            assertThat(secondResult.get()).extracting(JobEntity::getId).isEqualTo(jobId);
            assertThatResult(secondResult.get().getId(), JobStatus.RUNNING, null, 0);
        } else if (secondResult.isEmpty()) {
            assertThat(firstResult).isNotEmpty();
            assertThat(firstResult.get()).extracting(JobEntity::getId).isEqualTo(jobId);
            assertThatResult(firstResult.get().getId(), JobStatus.RUNNING, null, 0);
        }
    }

    private void claimJobInNewThread(CyclicBarrier executionStartBarrier, CyclicBarrier executionEndBarrier,
                                     AtomicReference<Optional<JobEntity>> threadResult) {
        new Thread(() -> {
            awaitUnchecked(executionStartBarrier);
            threadResult.set(jobEntityRepository.claimPendingJob(15));
            awaitUnchecked(executionEndBarrier);
        }).start();
    }

    private void awaitUnchecked(CyclicBarrier barrier) {
        try {
            barrier.await();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private @NonNull UUID createPendingJob(int waitingTimeMillis, int shouldSucceedAtAttempt, int maxAttempts) {
        JobEntity jobEntity = new JobEntity();
        jobEntity.setPayload("""
                {
                    "waitingTimeMillis": %d,
                    "shouldSucceedAtAttempt": %d
                }
                """.formatted(waitingTimeMillis, shouldSucceedAtAttempt));
        jobEntity.setStatus(JobStatus.PENDING);
        jobEntity.setMaxAttempts((short) maxAttempts);
        return jobEntityRepository.saveAndFlush(jobEntity).getId();
    }

    private void assertThatResult(UUID jobId, JobStatus expectedStatus, String expectedError, int expectedAttempt) {
        assertThatResult(jobId, expectedStatus, expectedError, (short) expectedAttempt);
    }

    private void assertThatResult(UUID jobId, JobStatus expectedStatus, String expectedError, short expectedAttempt) {
        Optional<JobEntity> job = jobEntityRepository.findById(jobId);
        assertThat(job).isNotEmpty();
        JobEntity jobEntity = job.get();
        assertThat(jobEntity.getStatus()).isEqualTo(expectedStatus);
        assertThat(jobEntity.getError()).isEqualTo(expectedError);
        assertThat(jobEntity.getAttempt()).isEqualTo(expectedAttempt);
    }
}
