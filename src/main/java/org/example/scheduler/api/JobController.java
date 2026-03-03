package org.example.scheduler.api;

import org.example.scheduler.domain.JobStatus;
import org.example.scheduler.infrastructure.db.JobEntity;
import org.example.scheduler.infrastructure.db.JobEntityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/job")
public class JobController {
    private final JobEntityRepository jobEntityRepository;
    private final short maxExecutionAttempts;

    public JobController(JobEntityRepository jobEntityRepository, @Value("${job.maxExecutionAttempts}") short maxExecutionAttempts) {
        this.jobEntityRepository = jobEntityRepository;
        this.maxExecutionAttempts = maxExecutionAttempts;
    }

    @PostMapping
    public UUID createJob(@RequestBody String payload) {
        // todo this should be moved out of the controller and some dto objects should be introduced
        JobEntity entity = new JobEntity();
        entity.setPayload(payload);
        entity.setStatus(JobStatus.PENDING);
        entity.setMaxAttempts(maxExecutionAttempts);
        return jobEntityRepository.save(entity).getId();
    }

    @GetMapping
    public Optional<JobEntity> getJob(@RequestParam UUID jobId) {
        return jobEntityRepository.findById(jobId);
    }
}
