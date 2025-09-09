package com.allocate.taskdispatcher.model;

import lombok.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job_metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobId;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    private String message;

    private Instant timestamp;

    private String source;
}

