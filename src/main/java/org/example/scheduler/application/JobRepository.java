package org.example.scheduler.application;

import org.example.scheduler.domain.Job;

import java.util.Optional;
import java.util.UUID;

public interface JobRepository {

    Optional<Job> claimPendingJob(int leaseSeconds);

    Job saveJob(Job job);

    Optional<Job> findJob(UUID uuid);
}
