package com.allocate.taskdispatcher.repository.mongo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.allocate.taskdispatcher.model.Job;
import com.allocate.taskdispatcher.model.JobStatus;

public interface JobMongoRepository extends MongoRepository<Job, String> {
    List<Job> findByStatus(JobStatus status);
}
