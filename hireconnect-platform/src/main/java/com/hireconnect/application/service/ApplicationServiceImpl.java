package com.hireconnect.application.service;

import com.hireconnect.application.entity.Application;
import com.hireconnect.application.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationRepository appRepo;

    @Override
    public Application submitApplication(Application application) {
        application.setStatus("Applied"); // Initial status
        return appRepo.save(application);
    }

    @Override
    public List<Application> getByCandidate(int candidateId) {
        return appRepo.findByCandidateId(candidateId);
    }

    @Override
    public List<Application> getByJob(int jobId) {
        return appRepo.findByJobId(jobId);
    }

    @Override
    public String updateStatus(int id, String status) {
        Application app = appRepo.findById(id).orElseThrow(() -> new RuntimeException("Not Found"));
        app.setStatus(status);
        appRepo.save(app);
        return "Status updated to: " + status;
    }

    @Override
    public void withdrawApplication(int id) {
        appRepo.deleteById(id);
    }

    @Override
    public Optional<Application> getById(int id) {
        return appRepo.findById(id);
    }

    @Override
    public int countByJob(int jobId) {
        return appRepo.countByJobId(jobId);
    }
}