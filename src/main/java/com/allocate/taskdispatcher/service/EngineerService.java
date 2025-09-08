package com.allocate.taskdispatcher.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.allocate.taskdispatcher.model.Engineer;
import com.allocate.taskdispatcher.repository.jpa.EngineerRepository;

import java.util.Optional;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;

    @Autowired
    public EngineerService(EngineerRepository engineerRepository) {
        this.engineerRepository = engineerRepository;
    }

    public Optional<Engineer> findSuitableEngineer(String location, String taskType, String priority) {
        return engineerRepository.findAvailableWithSkillset(location).stream()
                .filter(e -> e.getSkillset() != null && e.getSkillset().contains(taskType))
                .findFirst();
    }

}
