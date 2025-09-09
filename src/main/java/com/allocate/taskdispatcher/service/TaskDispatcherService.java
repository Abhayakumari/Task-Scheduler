package com.allocate.taskdispatcher.service;

import com.allocate.taskdispatcher.model.Engineer;
import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import com.allocate.taskdispatcher.repository.mongo.JobMongoRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskDispatcherService {

    private final KafkaTemplate<String, Job> kafkaTemplate;
    private final EngineerService engineerService;
    private final JobRepository jobRepository;
    private final JobMongoRepository jobMongoRepository;     // MongoDB
    private final JobMetadataService jobMetadataService;


    private static final String ASSIGNMENT_TOPIC = "assignment-request-topic";
    @Transactional
    public void dispatchJob(Job job) {
        if (job.getStatus() == JobStatus.UNALLOCATED) {
            Optional<Engineer> engineerOpt = engineerService.findSuitableEngineer(
                job.getLocation(), job.getTaskType(), job.getPriority()
            );

            if (engineerOpt.isPresent()) {
                Engineer engineer = engineerOpt.get();
                job.setAssignedEngineerId(engineer.getId());
                job.setStatus(JobStatus.PENDING_ALLOCATION);

                log.info("Dispatching job {} to engineer {}", job.getJobId(), engineer.getId());

                kafkaTemplate.send(ASSIGNMENT_TOPIC, job.getJobId(), job);
                
                jobRepository.save(job); // persist the updated status
                jobMongoRepository.save(job);
                
             //  Save job metadata
                jobMetadataService.logStatus(
                    job.getJobId(),
                    JobStatus.PENDING_ALLOCATION,
                    "Dispatched to engineer " + engineer.getId(),
                    "TaskDispatcherService"
                );
            } else {
                log.warn("No suitable engineer found for job {}", job.getJobId());
                               
                // Optionally save a metadata entry for failure to dispatch
                jobMetadataService.logStatus(
                    job.getJobId(),
                    JobStatus.UNALLOCATED,
                    "No suitable engineer found during dispatch",
                    "TaskDispatcherService"
                );
                // Job state is still UNALLOCATED, but you can handle retry/DLQ separately
            }
        }
    }
    
    
    @KafkaListener(topics = "job-submission-topic", groupId = "dispatcher-group")
    public void listen(Job job) {
        log.info("Received job from job-submission-topic: {}", job);
        dispatchJob(job);
    }
}
