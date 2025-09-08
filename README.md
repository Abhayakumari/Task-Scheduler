# TaskDispatcher Service

 Task Dispatcher pattern :
	• It receives tasks (e.g., "Assign a field engineer to a site visit")
	• It determines the right executor (engineer) based on rules (availability, location, priority, task type)
	• It dispatches the job to a third-party service (likely where assignment is finalized)
	• It changes the job status as it moves through stages (Unallocated → Allocated, etc.)

 Workflow Summary
	1. Job Ingested
		○ A new job is created with status Unallocated.
	2. Job Evaluated
		○ Dispatcher pulls jobs, filters for Unallocated, matches to an engineer based on:
			§ Availability
			§ Task Type
			§ Location Priority
		○ Updates status to Pending Allocation.
	3. Third-party Assignment
		○ Makes a call to a third-party service to confirm assignment.
		○ If successful: update job to Allocated.
		○ If failed: retry or route to DLQ (Dead Letter Queue) after N attempts.
	4. Timeout Handling
		○ If the third-party service does not respond within a timeout, the task is retried or marked as Assignment Timeout.


## Table of Contents

- [Installation](#installation)
- [Usage](#usage)

## Installation

1. Clone the repository:
    ```bash
    git clone
    ```
2. Navigate into the project directory:
    ```bash
    cd taskdispatcher
    ```
3. Start the required services (PostgreSQL, MongoDB, Kafka) with Docker Compose:
    ```bash
    docker-compose up -d
    ```
4. Build and run the Spring Boot app:
    ```bash
    ./mvnw spring-boot:run
    ```
    Or, if Maven is installed:
    ```bash
    mvn spring-boot:run
    ```

---

## Usage

- Jobs are submitted to the Kafka topic `job-submission-topic`.
- The service listens for incoming jobs, finds suitable engineers, and assigns jobs accordingly.
- Assigned jobs are sent to the Kafka topic `assignment-request-topic`.

Example of producing a job to Kafka (using Kafka CLI):

```bash
kafka-console-producer --topic job-submission-topic --broker-list localhost:9092
