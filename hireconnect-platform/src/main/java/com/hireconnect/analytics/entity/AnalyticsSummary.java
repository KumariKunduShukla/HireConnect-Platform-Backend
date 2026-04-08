package com.hireconnect.analytics.entity;

import lombok.Data;

/**
 * This is a POJO (Plain Old Java Object). 
 * It acts as a "Summary Sheet" that combines data from Jobs, 
 * Applications, and Interviews into one single report.
 */
@Data
public class AnalyticsSummary {
	
    private int totalJobs;           // How many openings does this recruiter have?
    
    private int totalApplications;   // Total resumes received across all jobs.
    
    private int shortlistedCount;    // Candidates moved to the interview stage.
    
    private int offeredCount;        // The "Success" count (Hired candidates).
    
    private int rejectedCount;       // Candidates who didn't match the criteria.
    
    private double avgTimeToHireDays;// Efficiency metric: How fast are we hiring?
    
    private double viewToApplyRatio; // Popularity metric: (Applications / Job Views).
}