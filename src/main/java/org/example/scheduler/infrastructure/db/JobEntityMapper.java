package org.example.scheduler.infrastructure.db;

import org.example.scheduler.domain.Job;

public class JobEntityMapper {

    Job fromEntity(JobEntity jobEntity) {
        return new Job(jobEntity.getId(), jobEntity.getPayload(), jobEntity.getStatus(), jobEntity.getError());
    }

    JobEntity toEntity(Job job) {
        JobEntity jobEntity = new JobEntity();
        jobEntity.setId(job.getId());
        jobEntity.setPayload(job.getPayload());
        jobEntity.setStatus(job.getStatus());
        jobEntity.setError(job.getError());
        return jobEntity;
    }
}
