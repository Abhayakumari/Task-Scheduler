package com.allocate.taskdispatcher.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(
    basePackages = "com.allocate.taskdispatcher.repository.mongo", //  change as needed
    mongoTemplateRef = "mongoTemplate"
)
public class MongoConfig {
    // You can define the MongoTemplate bean here if needed
}