package com.allocate.taskdispatcher.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.allocate.taskdispatcher.model.Engineer;
import com.allocate.taskdispatcher.repository.jpa.EngineerRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedEngineers(EngineerRepository engineerRepository) {
        return args -> {
            if (engineerRepository.count() == 0) {
                engineerRepository.saveAll(List.of(
                    new Engineer("eng1", "Alice", true, "New York", List.of("installation")),
                    new Engineer("eng2", "Bob", true, "San Francisco", List.of("repair", "installation")),
                    new Engineer("eng3", "Charlie", false, "Chicago", List.of("maintenance"))
                ));
                System.out.println("Engineer data seeded.");
            } else {
                System.out.println("Engineer data already exists. Skipping seeding.");
            }
        };
    }
}

