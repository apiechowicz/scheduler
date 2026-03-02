package org.example.scheduler.infrastructure.db;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DbConfig {
    @Bean
    JobEntityMapper jobEntityMapper() {
        return new JobEntityMapper();
    }

    @Bean
    JobDbRepository jobDbRepository(JobEntityRepository jobEntityRepository, JobEntityMapper jobEntityMapper) {
        return new JobDbRepository(jobEntityRepository, jobEntityMapper);
    }
}
