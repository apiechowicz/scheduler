package org.example.scheduler.application;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.example.scheduler.domain.Job;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class JobScheduler implements AutoCloseable {
    private final ScheduledExecutorService schedulingExecutor;
    private final Duration delay;
    private final JobExecutor jobExecutor;
    private final JobRepository jobRepository;
    private final boolean schedulingEnabled;
    private final int leaseSeconds;

    public JobScheduler(ScheduledExecutorService schedulingExecutor, Duration delay, JobExecutor jobExecutor,
                        JobRepository jobRepository, boolean schedulingEnabled, int leaseSeconds) {
        this.schedulingExecutor = schedulingExecutor;
        this.delay = delay;
        this.jobExecutor = jobExecutor;
        this.jobRepository = jobRepository;
        this.schedulingEnabled = schedulingEnabled;
        this.leaseSeconds = leaseSeconds;
    }

    @PostConstruct
    private void start() {
        if (schedulingEnabled) {
            schedulingExecutor.scheduleWithFixedDelay(this::performJobExecution, delay.toMillis(), delay.toMillis(), TimeUnit.MILLISECONDS);
        }
    }

    void performJobExecution() { // todo visibility changed from private to package private to allow easier testing
        Optional<Job> claimedPendingJob = jobRepository.claimPendingJob(leaseSeconds);
        if (claimedPendingJob.isEmpty()) {
            log.info("No pending jobs");
            return;
        }
        Job job = claimedPendingJob.get();
        log.info("Running job: {}. Attempt: {}. Payload: {}", job.getId(), job.getAttempt() + 1, job.getPayload());
        jobExecutor.execute(job);
    }

    @Override
    public void close() {
        schedulingExecutor.shutdown();
    }
}
