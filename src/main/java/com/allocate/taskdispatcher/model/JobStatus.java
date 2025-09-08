package com.allocate.taskdispatcher.model;

public enum JobStatus {
    UNALLOCATED,
    PENDING_ALLOCATION,
    ALLOCATED,
    FAILED,
    DLQ
}