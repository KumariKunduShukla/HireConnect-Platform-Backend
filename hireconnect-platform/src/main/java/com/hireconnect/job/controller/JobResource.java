package com.hireconnect.job.controller;

import com.hireconnect.job.entity.Job;
import com.hireconnect.job.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@CrossOrigin
public class JobResource {

    private final JobService service;

    public JobResource(JobService service) {
        this.service = service;
    }

    // This API is used to fetch all available jobs from the database
    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        List<Job> jobs = service.getAllJobs();

        // If no jobs are found, return no content
        if (jobs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        // If jobs exist, return them with status 200
        return ResponseEntity.ok(jobs);
    }

    // This API helps users search jobs based on keyword )
    @GetMapping("/search")
    public ResponseEntity<List<Job>> searchJobs(@RequestParam String keyword) {
        List<Job> jobs = service.searchJobs(keyword);

        if (jobs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(jobs);
    }

    // This API filters jobs based on location 
    @GetMapping("/location")
    public ResponseEntity<List<Job>> filterByLocation(@RequestParam String location) {
        List<Job> jobs = service.filterByLocation(location);

        if (jobs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(jobs);
    }

    // This API filters jobs based on category 
    @GetMapping("/category")
    public ResponseEntity<List<Job>> filterByCategory(@RequestParam String category) {
        List<Job> jobs = service.filterByCategory(category);

        if (jobs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(jobs);
    }
    
    // This API fetches only one job using its ID
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        Job job = service.getJobById(id);

        // If job not found, return 404
        if (job == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(job);
    }
}