package org.example.scheduler.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import lombok.extern.slf4j.Slf4j;
import org.example.scheduler.domain.Job;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
public class JobExecutor {
    private final ObjectReader jobReader;
    private final JobRepository jobRepository;

    public JobExecutor(ObjectMapper objectMapper, JobRepository jobRepository) {
        this.jobReader = objectMapper.readerFor(SimpleWaitingJob.class);
        this.jobRepository = jobRepository;
    }

    public void execute(Job job) {
        String error = null;
        try {
            SimpleWaitingJob simpleWaitingJob = jobReader.readValue(job.getPayload());
            Thread.sleep(simpleWaitingJob.waitingTimeMillis);
            if (job.getAttempt() + 1 != simpleWaitingJob.shouldSucceedAtAttempt) { // the attempt is incremented after the execution
                throw new JobExecutionException("Job failed: " + simpleWaitingJob);
            }
        } catch (Exception e) {
            log.error("Exception while running job: {}", job.getId(), e);
            error = e.getMessage();
        }
        updateJob(job, error);
    }

    @Transactional
    void updateJob(Job job, String error) {
        if (error == null) {
            job.setSucceeded();
        } else {
            if (job.getAttempt() + 1 < job.getMaxAttempts()) {
                job.setRetryable(error);
            } else {
                job.setFailed(error);
            }
        }
        jobRepository.saveJob(job);
    }

    private record SimpleWaitingJob(int waitingTimeMillis, int shouldSucceedAtAttempt) {
    }
}
