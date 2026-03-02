package org.example.scheduler.api;

import org.example.scheduler.domain.JobStatus;
import org.example.scheduler.infrastructure.db.JobEntity;
import org.example.scheduler.infrastructure.db.JobEntityRepository;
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
    private final JobEntityRepository jobEntityRepository; // todo use JobRepository instead

    public JobController(JobEntityRepository jobEntityRepository) {
        this.jobEntityRepository = jobEntityRepository;
    }

    @PostMapping
    public UUID createJob(@RequestBody String payload) {
        JobEntity entity = new JobEntity();
        entity.setPayload(payload);
        entity.setStatus(JobStatus.PENDING);
        return jobEntityRepository.save(entity).getId();
    }

    @GetMapping
    public Optional<JobEntity> getJob(@RequestParam UUID jobId) {
        return jobEntityRepository.findById(jobId);
    }
}
