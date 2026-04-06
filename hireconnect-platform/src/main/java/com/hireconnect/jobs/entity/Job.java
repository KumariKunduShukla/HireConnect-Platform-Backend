package com.hireconnect.jobs.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
public class Job {
	
    /* * Primary Key for the Job table. 
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int jobId;

    private String title;
    private String category;
    private String type;
    private String location;
    private double salaryMin;
    private double salaryMax;
    
    @Column(length = 2000)
    private String description;

    @ElementCollection
    private List<String> skills;

    private int experienceRequired;
    private int postedBy; // Stores the Recruiter's ID
    private String status; // Active/Closed

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private LocalDateTime postedAt;
}