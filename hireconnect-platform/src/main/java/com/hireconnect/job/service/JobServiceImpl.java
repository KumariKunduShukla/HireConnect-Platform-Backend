package com.hireconnect.job.service;

import com.hireconnect.job.entity.Job;
import com.hireconnect.job.repository.JobRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository repo;

    public JobServiceImpl(JobRepository repo) {
        this.repo = repo;
    }
    
    @Override
    public List<Job> getAllJobs() {
        return repo.findAll();
    }

    @Override
    public List<Job> searchJobs(String keyword) {
        return repo.findByTitleContainingIgnoreCase(keyword);
    }
    
    @Override
    public List<Job> filterByLocation(String location) {
        return repo.findByLocationContainingIgnoreCase(location);
    }

    @Override
    public List<Job> filterByCategory(String category) {
        return repo.findByCategory(category);
    }
    
    // Fetch a single job by its ID
    @Override
    public Job getJobById(Long id) {
        return repo.findById(id).orElse(null);
    }
}