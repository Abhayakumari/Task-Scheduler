package com.allocate.taskdispatcher.service;

import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import com.allocate.taskdispatcher.repository.mongo.JobMongoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobProducerService {

    private final KafkaTemplate<String, Job> kafkaTemplate;
    private final JobRepository jobRepository;             // PostgreSQL JPA repository
    private final JobMongoRepository jobMongoRepository;   // MongoDB repository

    private static final String TOPIC = "job-submission-topic";

    public void submitJob(Job job) {
        // 1. Save to PostgreSQL
        jobRepository.save(job);

        // 2. Save to MongoDB
        jobMongoRepository.save(job);

        // 3. Push to Kafka
        kafkaTemplate.send(TOPIC, job.getJobId(), job);
    }
}

