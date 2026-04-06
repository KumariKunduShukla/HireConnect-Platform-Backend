package com.hireconnect.application.service;

import com.hireconnect.application.entity.Application;
import java.util.List;
import java.util.Optional;

public interface ApplicationService {
	
    Application submitApplication(Application application);
    List<Application> getByCandidate(int candidateId);
    List<Application> getByJob(int jobId);
    String updateStatus(int id, String status);
    void withdrawApplication(int id);
    Optional<Application> getById(int id);
    int countByJob(int jobId);
}