package org.example.scheduler.domain;

public class Job implements Runnable {
    private JobStatus status;

    @Override
    public void run() {
        // todo
    }

    public void setRunning() {
        System.out.println("job set running");
        this.status = JobStatus.RUNNING;
    }

}
