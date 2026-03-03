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

    public Job(UUID id, String payload, JobStatus status, String error) {
        this.id = id;
        this.payload = payload;
        this.status = status;
        this.error = error;
    }

    public void setRunning() {
        status = JobStatus.RUNNING;
    }

    public void setSucceeded() {
        status = JobStatus.SUCCEEDED;
        error = null;
    }

    public void setFailed(String reason) {
        status = JobStatus.FAILED;
        error = reason;
    }
}
