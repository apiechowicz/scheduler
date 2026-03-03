package org.example.scheduler.application;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.example.scheduler.domain.Job;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class JobScheduler implements AutoCloseable {
    private final ScheduledExecutorService schedulingExecutor;
    private final Duration delay;
    private final JobExecutor jobExecutor;
    private final JobRepository jobRepository;

    public JobScheduler(ScheduledExecutorService schedulingExecutor, Duration delay, JobExecutor jobExecutor, JobRepository jobRepository) {
        this.schedulingExecutor = schedulingExecutor;
        this.delay = delay;
        this.jobExecutor = jobExecutor;
        this.jobRepository = jobRepository;
    }

    @PostConstruct
    private void start() {
        schedulingExecutor.scheduleWithFixedDelay(this::scheduleJobExecution, delay.toMillis(), delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    private void scheduleJobExecution() {
        List<Job> pendingJobs = jobRepository.findPendingJobs();
        if (pendingJobs.isEmpty()) {
            log.info("No pending jobs");
            return;
        }
        Job job = pendingJobs.get(0);
        log.info("Running job: {}. Attempt: {}. Payload: {}", job.getId(), job.getAttempt() + 1, job.getPayload());
        job.setRunning();
        jobRepository.saveJob(job);
        jobExecutor.execute(job);
    }

    @Override
    public void close() {
        schedulingExecutor.shutdown();
    }
}
