package org.example.scheduler.infrastructure.db;

import org.example.scheduler.application.JobRepository;
import org.example.scheduler.domain.Job;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JobDbRepository implements JobRepository {
    private final JobEntityRepository jobEntityRepository;
    private final JobEntityMapper jobEntityMapper;

    public JobDbRepository(JobEntityRepository jobEntityRepository, JobEntityMapper jobEntityMapper) {
        this.jobEntityRepository = jobEntityRepository;
        this.jobEntityMapper = jobEntityMapper;
    }

    @Override
    public List<Job> findPendingJobs() {
        List<JobEntity> pendingJobs = jobEntityRepository.findPendingJobs();
        return pendingJobs.stream()
                .map(jobEntityMapper::fromEntity)
                .toList();
    }

    @Override
    public Job saveJob(Job job) {
        JobEntity jobEntity = jobEntityRepository.findById(job.getId())
                .orElseGet(JobEntity::new);
        jobEntityMapper.mergeWithEntity(job, jobEntity);
        JobEntity saved = jobEntityRepository.saveAndFlush(jobEntity);
        return jobEntityMapper.fromEntity(saved);
    }

    @Override
    public Optional<Job> findJob(UUID uuid) {
        return jobEntityRepository.findById(uuid)
                .map(jobEntityMapper::fromEntity);
    }
}
