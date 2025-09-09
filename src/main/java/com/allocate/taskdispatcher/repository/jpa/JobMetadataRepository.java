package com.allocate.taskdispatcher.repository.jpa;

import com.allocate.taskdispatcher.model.JobMetadata;
import com.allocate.taskdispatcher.model.JobStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobMetadataRepository extends JpaRepository<JobMetadata, Long> {
    List<JobMetadata> findByJobId(String jobId);
    
    List<JobMetadata> findByJobIdOrderByTimestampDesc(UUID jobId);
List<JobMetadata> findByStatus(JobStatus status);
}
