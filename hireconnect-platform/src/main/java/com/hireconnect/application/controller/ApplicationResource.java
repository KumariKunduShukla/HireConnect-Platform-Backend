package com.hireconnect.application.controller;

import com.hireconnect.application.entity.Application;
import com.hireconnect.application.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
public class ApplicationResource {

    @Autowired
    private ApplicationService appService;

    // submit(Application): ResponseEntity
    @PostMapping("/submit")
    public ResponseEntity<Application> submit(@RequestBody Application application) {
        Application savedApp = appService.submitApplication(application);
        return ResponseEntity.ok(savedApp);
    }

    // getByCandidate(int): ResponseEntity<List>
    @GetMapping("/candidate/{id}")
    public ResponseEntity<List<Application>> getByCandidate(@PathVariable int id) {
        return ResponseEntity.ok(appService.getByCandidate(id));
    }

    // getByJob(int): ResponseEntity<List>
    @GetMapping("/job/{id}")
    public ResponseEntity<List<Application>> getByJob(@PathVariable int id) {
        return ResponseEntity.ok(appService.getByJob(id));
    }

    // updateStatus(int, String): ResponseEntity
    @PatchMapping("/status/{id}")
    public ResponseEntity<String> updateStatus(@PathVariable int id, @RequestParam String status) {
        String message = appService.updateStatus(id, status);
        return ResponseEntity.ok(message);
    }

    //  withdraw(int): ResponseEntity
    @DeleteMapping("/withdraw/{id}")
    public ResponseEntity<String> withdraw(@PathVariable int id) {
        appService.withdrawApplication(id);
        return ResponseEntity.ok("Application withdrawn successfully.");
    }

    // getById(int): ResponseEntity
    @GetMapping("/{id}")
    public ResponseEntity<Application> getById(@PathVariable int id) {
        return appService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}