package com.allocate.taskdispatcher.service;

import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import com.allocate.taskdispatcher.repository.mongo.JobMongoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RetryManager {

    private static final int MAX_RETRIES = 3;

    private final KafkaTemplate<String, Job> kafkaTemplate;
    private final JobRepository jobRepository;
    private final JobMongoRepository jobMongoRepository;
    private final JobMetadataService jobMetadataService;

    public void handleRetry(Job job, String reason) {
        int retryCount = job.getRetryCount();

        if (retryCount >= MAX_RETRIES) {
            job.setStatus(JobStatus.DLQ);
            kafkaTemplate.send("dlq-topic", job.getJobId().toString(), job);

            jobMetadataService.logStatus(
                job.getJobId(),
                JobStatus.DLQ,
                "Max retries reached. Moved to DLQ. Reason: " + reason,
                "RetryManager"
            );

            log.warn("Job ID {} moved to DLQ after {} retries", job.getJobId(), retryCount);

        } else {
            job.setRetryCount(retryCount + 1);
            kafkaTemplate.send("assignment-request-topic", job.getJobId().toString(), job);

            jobMetadataService.logStatus(
                job.getJobId(),
                job.getStatus(),
                "Retry #" + job.getRetryCount() + " due to: " + reason,
                "RetryManager"
            );

            log.info("Retrying Job ID {} (retry #{})", job.getJobId(), job.getRetryCount());
        }

        jobRepository.save(job);

        try {
            jobMongoRepository.save(job);
        } catch (Exception e) {
            log.error("Failed to save job {} to MongoDB in RetryManager", job.getJobId(), e);
        }
    }
}
