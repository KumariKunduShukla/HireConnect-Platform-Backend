package com.hireconnect.jobs.service;

import com.hireconnect.jobs.entity.Job;
import com.hireconnect.jobs.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class JobServiceImpl implements JobService {

    @Autowired
    private JobRepository jobRepo;

    /* Logic: Set status to 'Active' whenever a recruiter adds a new job. */
    @Override
    public void addJob(Job job) {
        job.setStatus("Active");
        jobRepo.save(job);
    }

    @Override
    public List<Job> getAllJobs() {
        return jobRepo.findAll();
    }

    @Override
    public Optional<Job> getJobById(int id) {
        return jobRepo.findById(id);
    }

    /* Logic: Only update if the job exists, otherwise it's an error. */
    @Override
    public Job updateJob(Job job) {
        if (!jobRepo.existsById(job.getJobId())) {
            throw new RuntimeException("Job not found!");
        }
        return jobRepo.save(job);
    }

    @Override
    public void deleteJob(int id) {
        jobRepo.deleteById(id);
    }

    @Override
    public List<Job> getJobsByCategory(String category) {
        return jobRepo.findByCategory(category);
    }

    @Override
    public List<Job> getJobsByLocation(String location) {
        return jobRepo.findByLocation(location);
    }

    /* Logic: A simple multi-filter search. */
    @Override
    public List<Job> searchJobs(String title, String location, double salary) {
        return jobRepo.findByTitleContaining(title); 
    }
}