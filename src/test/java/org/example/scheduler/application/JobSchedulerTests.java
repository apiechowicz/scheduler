package org.example.scheduler.application;

import org.example.scheduler.domain.JobStatus;
import org.example.scheduler.infrastructure.db.JobEntity;
import org.example.scheduler.infrastructure.db.JobEntityRepository;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class JobSchedulerTests {
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            "postgres:18.3-alpine3.23"
    );

    @Autowired
    private JobEntityRepository jobEntityRepository;

    @Autowired
    private JobScheduler jobScheduler;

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

    @Test
    void shouldNotExecuteJobWhenThereAreNoJobs() {
        // given
        assertThat(jobEntityRepository.findAll()).hasSize(0);

        // when
        jobScheduler.performJobExecution();

        // then
        assertThat(jobEntityRepository.findAll()).hasSize(0);
    }

    @Test
    void shouldSuccessfullyExecuteJob() {
        // given
        UUID jobId = createPendingJob(0, 1, 1);

        // when
        jobScheduler.performJobExecution();

        // then
        assertThatResult(jobId, JobStatus.SUCCEEDED, null, 1);
    }

    @Test
    void shouldRetryFailedJob() {
        // given
        UUID jobId = createPendingJob(0, 2, 2);

        // when
        jobScheduler.performJobExecution();

        // then
        assertThatResult(jobId, JobStatus.PENDING, "Job failed: SimpleWaitingJob[waitingTimeMillis=0, shouldSucceedAtAttempt=2]", 1);

        // and when
        jobScheduler.performJobExecution();

        // then
        assertThatResult(jobId, JobStatus.SUCCEEDED, null, 2);
    }

    @Test
    void shouldFailJobAfterExhaustingRetries() {
        // given
        UUID jobId = createPendingJob(0, 3, 2);

        // when
        jobScheduler.performJobExecution();

        // then
        assertThatResult(jobId, JobStatus.PENDING, "Job failed: SimpleWaitingJob[waitingTimeMillis=0, shouldSucceedAtAttempt=3]", 1);

        // and when
        jobScheduler.performJobExecution();

        // then
        assertThatResult(jobId, JobStatus.FAILED, "Job failed: SimpleWaitingJob[waitingTimeMillis=0, shouldSucceedAtAttempt=3]", 2);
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
