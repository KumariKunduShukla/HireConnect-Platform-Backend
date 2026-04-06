package com.hireconnect.interview.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int interviewId;
    
    // We link this to the Application ID from UC4
    private int applicationId; 
    
    // Using LocalDateTime to store both date and time (e.g., 10th April at 2:00 PM)
    private LocalDateTime scheduledAt;
    
    private String mode;      // Can be "Online" or "In-Person"
    private String meetLink;  // Zoom/Google Meet link for Online interviews
    private String location;  // Office address for In-Person interviews
    private String status;    // Tracks lifecycle: Scheduled -> Confirmed -> Rescheduled
    private String notes;     // Any special instructions for the candidate
}