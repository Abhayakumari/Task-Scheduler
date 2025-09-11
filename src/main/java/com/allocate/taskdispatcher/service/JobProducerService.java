package com.allocate.taskdispatcher.service;

import com.allocate.taskdispatcher.metrics.JobMetricsService;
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
    private final JobRepository jobRepository;   
    private final JobMongoRepository jobMongoRepository;
    private final JobMetricsService jobMetricsService;

    private static final String TOPIC = "job-submission-topic";

    public void submitJob(Job job) {
		try {
			jobRepository.save(job);
			jobMongoRepository.save(job);
			kafkaTemplate.send(TOPIC, job.getJobId(), job);
			jobMetricsService.incrementJobSubmitted();
		} 
        catch(Exception e) {
            jobMetricsService.incrementJobErrors();
            jobMetricsService.incrementKafkaPublishErrors();
            throw e;
        }
    }
}

