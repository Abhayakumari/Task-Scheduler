package com.allocate.taskdispatcher.metrics;


import io.micrometer.core.instrument.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class JobMetricsService {

    private final MeterRegistry meterRegistry;

    public void incrementJobSubmitted() {
        meterRegistry.counter("job_total_count").increment();
    }

    public void incrementJobSuccess() {
        meterRegistry.counter("job_success_count").increment();
    }

    public void incrementJobFailure() {
        meterRegistry.counter("job_failed_count").increment();
    }

    public void incrementJobInDLQ() {
        meterRegistry.counter("job_in_dlq_count").increment();
    }

    public void incrementRetryCount() {
        meterRegistry.counter("job_retry_count").increment();
    }

    public void incrementMetadataLogged(String jobId) {
        meterRegistry.counter("job_metadata_logged_count", "jobId", jobId).increment();
    }

    public void recordSubmissionLatency(long durationMs) {
        meterRegistry.timer("job_submission_latency_ms").record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void recordThirdPartyLatency(long durationMs) {
        meterRegistry.timer("job_third_party_latency_ms").record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void updateJobStatusGauge(String status, int count) {
        Gauge.builder("job_status_count", () -> count)
             .tag("status", status)
             .register(meterRegistry);
    }

    public void updateJobsPerEngineer(String engineerId, int count) {
        Gauge.builder("jobs_per_engineer", () -> count)
             .tag("engineerId", engineerId)
             .register(meterRegistry);
    }

    public void incrementJobErrors() {
        meterRegistry.counter("job_errors_total").increment();
    }

    // System-level metrics
    public void incrementKafkaPublishErrors() {
        meterRegistry.counter("kafka_publish_errors_total").increment();
    }

    public void incrementKafkaConsumeErrors() {
        meterRegistry.counter("kafka_consume_errors_total").increment();
    }

    public void incrementThirdPartyFailures() {
        meterRegistry.counter("third_party_call_failures").increment();
    }

    public void incrementDbWriteFailures() {
        meterRegistry.counter("db_write_failures_total").increment();
    }

    public void updateRetryQueueSize(int size) {
        Gauge.builder("retry_queue_size", () -> size).register(meterRegistry);
    }

    public void updateDLQSize(int size) {
        Gauge.builder("dlq_size", () -> size).register(meterRegistry);
    }
}

