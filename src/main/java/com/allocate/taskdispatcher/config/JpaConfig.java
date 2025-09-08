package com.allocate.taskdispatcher.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
    basePackages = "com.allocate.taskdispatcher.repository.jpa" //  change as needed
)
public class JpaConfig {
    // Additional JPA configs (DataSource, EntityManagerFactory) if needed
}
