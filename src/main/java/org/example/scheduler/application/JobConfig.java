package org.example.scheduler.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class JobConfig {
    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    JobExecutor jobExecutor(ObjectMapper objectMapper, JobRepository jobRepository) {
        return new JobExecutor(objectMapper, jobRepository);
    }

    @Bean
    ScheduledExecutorService schedulingExecutor() {
        return Executors.newSingleThreadScheduledExecutor();
    }

    @Bean
    JobScheduler jobScheduler(ScheduledExecutorService schedulingExecutor,
                              @Value("${scheduler.delay:PT15S}") Duration delay,
                              JobExecutor jobExecutor,
                              JobRepository jobRepository,
                              @Value("${job.schedulingEnabled}") boolean schedulingEnabled,
                              @Value("${job.leaseSeconds}") int leaseSeconds
    ) {
        return new JobScheduler(schedulingExecutor, delay, jobExecutor, jobRepository, schedulingEnabled, leaseSeconds);
    }
}
