package com.allocate.taskdispatcher.Listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import com.allocate.taskdispatcher.repository.mongo.JobMongoRepository;
import com.allocate.taskdispatcher.service.TaskDispatcherService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class AssignmentResponseListener {

    private final JobRepository jobRepository;
    private final JobMongoRepository jobMongoRepository;
    private final KafkaTemplate<String, Job> kafkaTemplate;

    private static final int MAX_RETRIES = 3;

    @Transactional
    @KafkaListener(topics = "assignment-response-topic")
    public void handleAssignmentResponse(Job job) {
        try {
            if (Boolean.TRUE.equals(job.getAssignmentSuccess())) {
                job.setStatus(JobStatus.ALLOCATED);
                log.info("Job ID {} successfully allocated", job.getJobId());

            } else {
                int retryCount = job.getRetryCount();

                if (retryCount >= MAX_RETRIES) {
                    job.setStatus(JobStatus.DLQ);
                    kafkaTemplate.send("dlq-topic", job.getJobId(), job);
                    log.warn("Job ID {} sent to DLQ after {} retries", job.getJobId(), retryCount);
                } else {
                    job.setRetryCount(retryCount + 1);
                    kafkaTemplate.send("assignment-request-topic", job.getJobId(), job);
                    log.info("Retrying Job ID {} (retry #{})", job.getJobId(), job.getRetryCount());
                }
            }

            // Save to PostgreSQL (Transactional)
            jobRepository.save(job);

            // Save to MongoDB (non-transactional)
            try {
                jobMongoRepository.save(job);
            } catch (Exception e) {
                log.error("Failed to save job {} to MongoDB", job.getJobId(), e);
                // Optionally queue for retry or audit
            }

        } catch (Exception e) {
            log.error("Failed to handle assignment response for job {}", job.getJobId(), e);
            // Kafka will retry this message if not acknowledged (based on your config)
            throw e; // Re-throw to let Kafka handle retry, if enabled
        }
    }
}

