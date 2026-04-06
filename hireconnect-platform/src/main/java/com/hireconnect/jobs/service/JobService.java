package com.hireconnect.jobs.service;

import com.hireconnect.jobs.entity.Job;
import java.util.List;
import java.util.Optional;

public interface JobService {
	
    void addJob(Job job);
    List<Job> getAllJobs();
    Optional<Job> getJobById(int id);
    Job updateJob(Job job);
    void deleteJob(int id);
    List<Job> getJobsByCategory(String category);
    List<Job> getJobsByLocation(String location);
    List<Job> searchJobs(String title, String location, double salary);
}