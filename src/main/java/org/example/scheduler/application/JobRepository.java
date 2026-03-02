package org.example.scheduler.application;

import org.example.scheduler.domain.Job;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository {

    List<Job> findPendingJobs();

    Job saveJob(Job job);

    Optional<Job> findJob(UUID uuid);
}
