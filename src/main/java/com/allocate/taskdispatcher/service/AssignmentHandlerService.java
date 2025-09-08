package com.allocate.taskdispatcher.service;

import com.allocate.taskdispatcher.model.Job;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentHandlerService {

    private final RestTemplate restTemplate;
    private final KafkaTemplate<String, Job> kafkaTemplate;
    private static final String OUTPUT_TOPIC = "assignment-response-topic";

    @KafkaListener(topics = "assignment-request-topic", groupId = "assignment-handler-group")
    public void handleAssignment(Job job) {
        log.info("Handling assignment for Job ID: {}", job.getJobId());

        boolean success = callThirdParty(job);
        job.setAssignmentSuccess(success);

        log.info("Assignment result for Job ID {}: {}", job.getJobId(), success ? "SUCCESS" : "FAILURE");

        kafkaTemplate.send(OUTPUT_TOPIC, job.getJobId(), job);
    }

    private boolean callThirdParty(Job job) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Job> request = new HttpEntity<>(job, headers);
            String url = "http://localhost:8089/assign";

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            log.info("Response from 3rd-party: {}", response.getBody());

            if (response.getBody() != null && response.getBody().containsKey("success")) {
                Object successValue = response.getBody().get("success");
                return Boolean.parseBoolean(successValue.toString());
            } else {
                log.warn("Missing 'success' in response body.");
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to call 3rd-party API", e);
            return false;
        }
    }
}