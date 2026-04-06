package com.hireconnect.application.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int applicationId;
    
    private int jobId;         // Links to Job-Service
    private int candidateId;   // Links to Profile-Service
    
    private String status;      // Applied, Shortlisted, etc.
    private String coverLetter;
    private String resumeUrl;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime appliedAt;
}