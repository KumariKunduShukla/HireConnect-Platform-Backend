package com.hireconnect.interview.controller;

import com.hireconnect.interview.entity.Interview;
import com.hireconnect.interview.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/interviews")
public class InterviewResource {

    @Autowired
    private InterviewService itvService;

 
    @PostMapping("/schedule")
    public ResponseEntity<Interview> schedule(@RequestBody Interview itv) {
        return ResponseEntity.ok(itvService.scheduleInterview(itv));
    }

    @PatchMapping("/confirm/{id}")
    public ResponseEntity<String> confirm(@PathVariable int id) {
        return ResponseEntity.ok(itvService.confirmInterview(id));
    }
    
    @PatchMapping("/reschedule/{id}")
    public ResponseEntity<Interview> reschedule(
            @PathVariable int id, 
            @RequestParam String newTime) {
        // Parsing the string date from the URL into a Java LocalDateTime object
        LocalDateTime time = LocalDateTime.parse(newTime);
        return ResponseEntity.ok(itvService.rescheduleInterview(id, time));
    }
    
    @GetMapping("/application/{appId}")
    public ResponseEntity<List<Interview>> getByApplication(@PathVariable int appId) {
        // Fetch the actual list from service
        List<Interview> interviews = itvService.getByApplication(appId);
        
        // Return the List object
        return ResponseEntity.ok(interviews);
    }
    
    @GetMapping("/status")
    public ResponseEntity<List<Interview>> getByStatus(@RequestParam String status) {
        // This looks for the ?status= part of your Postman URL
        List<Interview> list = itvService.getByStatus(status);
        return ResponseEntity.ok(list);
    }
    
    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<String> cancel(@PathVariable int id) {
        itvService.cancelInterview(id);
        return ResponseEntity.ok("Interview deleted from system.");
    }
}