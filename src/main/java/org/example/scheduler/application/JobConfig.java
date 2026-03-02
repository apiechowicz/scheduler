package org.example.scheduler.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class JobConfig {
    @Bean
    ExecutorService executorService(@Value("${executor.threads:1}") int executorThreads) {
        return Executors.newFixedThreadPool(executorThreads);
    }

    @Bean
    JobExecutor jobExecutor(ExecutorService executorService) {
        return new JobExecutor(executorService);
    }

    @Bean
    ScheduledExecutorService schedulingExecutor() {
        return Executors.newSingleThreadScheduledExecutor();
    }

    @Bean
    JobScheduler jobScheduler(ScheduledExecutorService schedulingExecutor,
                              @Value("${scheduler.delay:PT15S}") Duration delay,
                              JobExecutor jobExecutor,
                              JobRepository jobRepository
    ) {
        return new JobScheduler(schedulingExecutor, delay, jobExecutor, jobRepository);
    }
}
