package com.hireconnect.jobs.controller;

import com.hireconnect.jobs.entity.Job;
import com.hireconnect.jobs.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobResource {
    @Autowired private JobService jobService;

    @PostMapping("/add")
    public ResponseEntity<String> addJob(@RequestBody Job job) {
        jobService.addJob(job);
        return ResponseEntity.ok("Job Added");
    }

    @GetMapping("/all")
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable int id) {
        return jobService.getJobById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{cat}")
    public ResponseEntity<List<Job>> getByCategory(@PathVariable String cat) {
        return ResponseEntity.ok(jobService.getJobsByCategory(cat));
    }

    @GetMapping("/location/{loc}")
    public ResponseEntity<List<Job>> getByLocation(@PathVariable String loc) {
        return ResponseEntity.ok(jobService.getJobsByLocation(loc));
    }

    @PutMapping("/update")
    public ResponseEntity<Job> updateJob(@RequestBody Job job) {
        return ResponseEntity.ok(jobService.updateJob(job));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteJob(@PathVariable int id) {
        jobService.deleteJob(id);
        return ResponseEntity.ok("Deleted");
    }
}