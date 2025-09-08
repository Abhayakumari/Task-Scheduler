package com.allocate.taskdispatcher.controller;

import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import com.allocate.taskdispatcher.service.JobProducerService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobProducerService jobProducerService;
    private final JobRepository jobRepository;

    @PostMapping
    public ResponseEntity<Map<String, String>> submitJob(@RequestBody Job job) {
        String jobId = UUID.randomUUID().toString();
        job.setJobId(jobId);
        job.setStatus(JobStatus.UNALLOCATED);
        job.setRetryCount(0);
        job.setAssignmentSuccess(null);

        jobRepository.save(job);
        jobProducerService.submitJob(job);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("jobId", jobId, "message", "Job submitted"));
        }

    @GetMapping("/{jobId}")
    public Job getJob(@PathVariable String jobId) {
        return jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
    }
}

