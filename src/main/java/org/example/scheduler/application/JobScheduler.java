package org.example.scheduler.application;

import jakarta.annotation.PostConstruct;

import java.time.Duration;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class JobScheduler implements AutoCloseable {
    private final ScheduledExecutorService schedulingExecutor;
    private final Duration delay;
    private final JobExecutor jobExecutor;

    public JobScheduler(ScheduledExecutorService schedulingExecutor, Duration delay, JobExecutor jobExecutor) {
        this.schedulingExecutor = schedulingExecutor;
        this.delay = delay;
        this.jobExecutor = jobExecutor;
    }

    @PostConstruct
    private void start() {
        schedulingExecutor.scheduleWithFixedDelay(this::scheduleJobExecution, delay.toMillis(), delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    private void scheduleJobExecution() {
        // get from db
        // execute
        System.out.println("doing stuff");
    }

    @Override
    public void close() {
        schedulingExecutor.shutdown();
    }
}
