package com.hireconnect.interview.repository;

import com.hireconnect.interview.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Integer> {
    
    // Find all interview rounds for a specific job application
    List<Interview> findByApplicationId(int applicationId);
    
    // Filter interviews by status
    List<Interview> findByStatus(String status);
}