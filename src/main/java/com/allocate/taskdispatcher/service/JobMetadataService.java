package com.allocate.taskdispatcher.service;

import com.allocate.taskdispatcher.model.JobMetadata;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobMetadataService {

    private final JobMetadataRepository metadataRepository;

    public void logStatus(String jobId, JobStatus status, String message, String source) {
        metadataRepository.save(
            JobMetadata.builder()
                .jobId(jobId)
                .status(status)
                .message(message)
                .timestamp(Instant.now())
                .source(source)
                .build()
        );
    }
}

