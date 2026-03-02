package org.example.scheduler.domain;

import lombok.Getter;

import java.util.UUID;

public class Job implements Runnable {
    @Getter
    private final UUID id;
    @Getter
    private final String payload;
    @Getter
    private JobStatus status;

    public Job(UUID id, String payload, JobStatus status) {
        this.id = id;
        this.payload = payload;
        this.status = status;
    }

    @Override
    public void run() {
        // todo
    }

    public void setRunning() {
        System.out.println("job set running");
        this.status = JobStatus.RUNNING;
    }
}
