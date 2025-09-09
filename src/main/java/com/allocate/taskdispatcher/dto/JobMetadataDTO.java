package com.allocate.taskdispatcher.dto;

import com.allocate.taskdispatcher.model.JobStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class JobMetadataDTO {
    private JobStatus status;
    private String message;
    private Instant timestamp;
    private String source;
}
