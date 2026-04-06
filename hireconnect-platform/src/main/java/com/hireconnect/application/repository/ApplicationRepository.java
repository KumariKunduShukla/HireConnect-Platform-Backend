package com.hireconnect.application.repository;

import com.hireconnect.application.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {
	
    List<Application> findByCandidateId(int candidateId);
    List<Application> findByJobId(int jobId);
    List<Application> findByStatus(String status);
    
    // Checks if a candidate already applied to a specific job
    Optional<Application> findFirstByJobIdAndCandidateId(int jobId, int candidateId);
    
    List<Application> findByAppliedAtBetween(LocalDateTime start, LocalDateTime end);
    
    int countByJobId(int jobId);
}