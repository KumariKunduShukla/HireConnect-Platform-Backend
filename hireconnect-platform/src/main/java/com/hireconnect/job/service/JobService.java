package com.hireconnect.job.service;

import com.hireconnect.job.entity.Job;
import java.util.List;

public interface JobService {

    List<Job> getAllJobs();

    List<Job> searchJobs(String keyword);

    List<Job> filterByLocation(String location);

    List<Job> filterByCategory(String category);
    
    // This method fetches a single job using its ID
    Job getJobById(Long id);
}