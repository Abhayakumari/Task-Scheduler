package com.allocate.taskdispatcher.controller;

import com.allocate.taskdispatcher.dto.JobMetadataDTO;
import com.allocate.taskdispatcher.dto.JobMonitoringResponse;
import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobMetadata;
import com.allocate.taskdispatcher.model.JobStatus;
import com.allocate.taskdispatcher.repository.jpa.JobMetadataRepository;
import com.allocate.taskdispatcher.repository.jpa.JobRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/monitoring/job")
@RequiredArgsConstructor
@Tag(name = "Job Monitoring", description = "API to monitor job status and metadata history")
public class JobMonitoringController {

    private final JobRepository jobRepository;
    private final JobMetadataRepository jobMetadataRepository;

    @Operation(
        summary = "Get job status and history",
        description = "Fetches the current job status and full metadata history",
        responses = {
            @ApiResponse(responseCode = "200", description = "Job metadata retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid job ID"),
            @ApiResponse(responseCode = "404", description = "Job not found")
        }
    )
    @GetMapping("/{jobId}")
    public ResponseEntity<JobMonitoringResponse> getJobDetails(@PathVariable String jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));

        List<JobMetadata> metadataList = jobMetadataRepository.findByJobId(jobId);

        List<JobMetadataDTO> metadataDTOs = metadataList.stream()
                .map(meta -> JobMetadataDTO.builder()
                        .status(meta.getStatus())
                        .message(meta.getMessage())
                        .timestamp(meta.getTimestamp())
                        .source(meta.getSource())
                        .build())
                .collect(Collectors.toList());

        JobMonitoringResponse response = JobMonitoringResponse.builder()
                .jobId(job.getJobId())
                .status(job.getStatus())
                .assignedEngineerId(job.getAssignedEngineerId())
                .metadataHistory(metadataDTOs)
                .build();

        return ResponseEntity.ok(response);
    }
    
    
    @GetMapping("/{jobId}/metadata")
    @Operation(summary = "Get full job metadata history by job ID")
    public List<JobMetadata> getMetadataHistory(@PathVariable UUID jobId) {
        return jobMetadataRepository.findByJobIdOrderByTimestampDesc(jobId);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get jobs by current status")
    public List<JobMetadata> getJobsByStatus(@PathVariable JobStatus status) {
        return jobMetadataRepository.findByStatus(status);
    }
}
