package com.allocate.taskdispatcher.repository.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.allocate.taskdispatcher.model.Engineer;

public interface EngineerRepository extends JpaRepository<Engineer, String> {
    List<Engineer> findByAvailableTrueAndLocationIgnoreCase(String location);
    
    @Query("SELECT e FROM Engineer e LEFT JOIN FETCH e.skillset WHERE e.available = true AND LOWER(e.location) = LOWER(:location)")
    List<Engineer> findAvailableWithSkillset(@Param("location") String location);

    
}
