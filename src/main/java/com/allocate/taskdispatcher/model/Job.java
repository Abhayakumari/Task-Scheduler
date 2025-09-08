package com.allocate.taskdispatcher.model;

import jakarta.persistence.*;
import lombok.*;

import org.springframework.data.mongodb.core.mapping.Document;

@Entity
@Document(collection = "jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    private String jobId;

    private String taskType;

    private String location;

    private String priority;

    private String assignedEngineerId;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    private Boolean assignmentSuccess;

    private int retryCount;
}
