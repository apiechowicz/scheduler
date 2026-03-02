package org.example.scheduler.application;

import org.example.scheduler.domain.Job;

import java.util.Optional;
import java.util.UUID;

public interface JobRepository {

    Optional<Job> findJob(UUID uuid);
}
