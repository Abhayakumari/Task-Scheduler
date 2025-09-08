package com.allocate.taskdispatcher.repository.jpa;

import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, String> {
    List<Job> findByStatus(JobStatus status);
}