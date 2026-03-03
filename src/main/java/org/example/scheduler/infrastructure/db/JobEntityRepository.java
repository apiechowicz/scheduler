package org.example.scheduler.infrastructure.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobEntityRepository extends JpaRepository<JobEntity, UUID> {
    @NativeQuery("""
            UPDATE job
            SET status = 'RUNNING',
                locked_until = now() + (:leaseSeconds || ' seconds')::interval,
                updated_at = now()
            WHERE id IN (
              SELECT id
              FROM job
              WHERE status = 'PENDING' AND (locked_until IS NULL OR locked_until < now())
              ORDER BY created_at
              FOR UPDATE SKIP LOCKED
              LIMIT 1
            )
            RETURNING *;
            """)
    Optional<JobEntity> claimPendingJob(int leaseSeconds);
}
