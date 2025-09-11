package com.allocate.taskdispatcher.listener;

import com.allocate.taskdispatcher.metrics.JobMetricsService;
import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import com.allocate.taskdispatcher.repository.mongo.JobMongoRepository;
import com.allocate.taskdispatcher.service.JobMetadataService;
import com.allocate.taskdispatcher.service.RetryManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class AssignmentResponseListener {

    private final JobRepository jobRepository;
    private final JobMongoRepository jobMongoRepository;
    private final JobMetadataService jobMetadataService;
    private final RetryManager retryManager;
    private final JobMetricsService jobMetricsService;

    @Transactional
    @KafkaListener(topics = "assignment-response-topic")
    public void handleAssignmentResponse(Job job,
                                         @Header(KafkaHeaders.RECEIVED_KEY) String key) {
        try {
            //  Idempotency check
            Optional<Job> existingOpt = jobRepository.findById(job.getJobId());
            if (existingOpt.isPresent()) {
                Job existingJob = existingOpt.get();
                if (existingJob.getStatus() == JobStatus.ALLOCATED || existingJob.getStatus() == JobStatus.DLQ) {
                    log.info("Skipping duplicate/processed job {} with status {}", job.getJobId(), existingJob.getStatus());
                    return;
                }
            }

            //  Assignment outcome handling
            if (Boolean.TRUE.equals(job.getAssignmentSuccess())) {
                job.setStatus(JobStatus.ALLOCATED);
                jobMetadataService.logStatus(
                    job.getJobId(),
                    JobStatus.ALLOCATED,
                    "Job successfully allocated",
                    "AssignmentResponseListener"
                );

                log.info("Job ID {} successfully allocated", job.getJobId());

            } else {
                retryManager.handleRetry(job, "Assignment failed");
                return; // Already handled inside retry manager
            }

            jobRepository.save(job);

            try {
                jobMongoRepository.save(job);
                jobMetricsService.incrementJobSuccess();
            } catch (Exception e) {
            	jobMetricsService.incrementJobFailure();
                log.error("Failed to save job {} to MongoDB", job.getJobId(), e);
            }

        } catch (Exception e) {
            log.error("Failed to handle assignment response for job {}", job.getJobId(), e);
            jobMetricsService.incrementJobFailure();
            throw e; // Allow Kafka  to retry testing
        }
    }
}
