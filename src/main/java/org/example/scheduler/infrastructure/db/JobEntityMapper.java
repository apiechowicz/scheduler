package org.example.scheduler.infrastructure.db;

import org.example.scheduler.domain.Job;

public class JobEntityMapper {
    // todo implement methods

    Job fromEntity(JobEntity jobEntity) {
        return new Job();
    }

    JobEntity toEntity(Job job) {
        return new JobEntity();
    }
}
