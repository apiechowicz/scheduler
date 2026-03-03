package org.example.scheduler.infrastructure.db;

import org.example.scheduler.domain.Job;

public class JobEntityMapper {

    Job fromEntity(JobEntity jobEntity) {
        return new Job(
                jobEntity.getId(),
                jobEntity.getPayload(),
                jobEntity.getStatus(),
                jobEntity.getError(),
                jobEntity.getAttempt(),
                jobEntity.getMaxAttempts()
        );
    }

    void mergeWithEntity(Job job, JobEntity jobEntity) {
        jobEntity.setId(job.getId());
        jobEntity.setPayload(job.getPayload());
        jobEntity.setStatus(job.getStatus());
        jobEntity.setError(job.getError());
        jobEntity.setAttempt(job.getAttempt());
        jobEntity.setMaxAttempts(job.getMaxAttempts());
    }
}
