package org.example.scheduler.domain;

import lombok.Getter;

import java.util.UUID;

public class Job {
    @Getter
    private final UUID id;
    @Getter
    private final String payload;
    @Getter
    private JobStatus status;
    @Getter
    private String error;
    @Getter
    private short attempt;
    @Getter
    private final short maxAttempts;

    public Job(UUID id, String payload, JobStatus status, String error, short attempt, short maxAttempts) {
        this.id = id;
        this.payload = payload;
        this.status = status;
        this.error = error;
        this.attempt = attempt;
        this.maxAttempts = maxAttempts;
    }

    public void setRunning() {
        status = JobStatus.RUNNING;
    }

    public void setSucceeded() {
        status = JobStatus.SUCCEEDED;
        error = null;
        attempt++;
    }

    public void setRetryable(String reason) {
        status = JobStatus.PENDING;
        error = reason;
        attempt++;
    }

    public void setFailed(String reason) {
        status = JobStatus.FAILED;
        error = reason;
        attempt++;
    }
}
