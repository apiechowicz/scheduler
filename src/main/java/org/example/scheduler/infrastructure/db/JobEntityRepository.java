package org.example.scheduler.infrastructure.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobEntityRepository extends JpaRepository<JobEntity, UUID> {

    @NativeQuery("""
            SELECT *
            FROM job
            WHERE status = 'PENDING'
            ORDER BY created_at
            LIMIT 25;
            """)
    List<JobEntity> findPendingJobs(); // todo: future consideration: use pagination
}
