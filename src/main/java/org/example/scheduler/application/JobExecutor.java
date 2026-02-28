package org.example.scheduler.application;

import org.example.scheduler.domain.Job;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class JobExecutor implements AutoCloseable {
    private final ExecutorService executorService;

    public JobExecutor(ExecutorService executorService) {
        this.executorService = executorService;
    }

    public void execute(Job job) {
        Future<?> submit = executorService.submit(job);
        // todo wait on submitted job
    }

    @Override
    public void close() throws Exception {
        executorService.shutdown();
    }
}
