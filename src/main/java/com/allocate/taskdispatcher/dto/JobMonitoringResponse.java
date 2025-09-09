package com.allocate.taskdispatcher.dto;

import com.allocate.taskdispatcher.model.JobStatus;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class JobMonitoringResponse {
    private String jobId;
    private JobStatus status;
    private String assignedEngineerId;
    private List<JobMetadataDTO> metadataHistory;
}
