package com.hireconnect.analytics.service;

import com.hireconnect.analytics.entity.AnalyticsSummary;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    //  In the next step, we will @Autowire JobRepository and AppRepository 
    // to replace these "hardcoded" numbers with real database counts.

    @Override
    public int getJobViewCount(int jobId) {
        // Simulating that 150 people clicked on this job link
        return 150; 
    }

    @Override
    public int getAppCountByJob(int jobId) {
        // Simulating that out of those 150, 25 actually uploaded a resume
        return 25; 
    }

    @Override
    public double getViewToApplyRatio(int jobId) {
        int views = getJobViewCount(jobId);
        int apps = getAppCountByJob(jobId);
        
        // Safety Check: Avoid dividing by zero if a job has 0 views
        return (views > 0) ? ((double) apps / views) * 100 : 0.0;
    }

    @Override
    public AnalyticsSummary getPipelineStats(int recruiterId) {
        // We create a new 'Report Card' and fill it with data for this specific Recruiter
        AnalyticsSummary stats = new AnalyticsSummary();
        
        stats.setTotalJobs(10);
        stats.setTotalApplications(120);
        stats.setShortlistedCount(35); // Out of 120, 35 are good candidates
        stats.setOfferedCount(8);      // 8 people got the job
        stats.setRejectedCount(40);    // 40 were not a fit
        
        // Calculating the ratio for the whole company
        stats.setViewToApplyRatio(18.5); 
        
        return stats;
    }

    @Override
    public AnalyticsSummary getPlatformStats() {
        // This is for the "Super Admin" to see how the whole platform is performing
        AnalyticsSummary globalStats = new AnalyticsSummary();
        globalStats.setTotalJobs(1500); // 1500 jobs posted across the platform
        globalStats.setTotalApplications(9000);
        return globalStats;
    }

    @Override
    public Map<String, Long> getTopJobCategories() {
        // Logic to show which skills are in high demand
        Map<String, Long> trending = new HashMap<>();
        trending.put("Java Developer", 50L);
        trending.put("React Frontend", 35L);
        trending.put("Python Data Science", 20L);
        return trending;
    }

    @Override
    public double getTimeToHire(int jobId) {
        // Usually: (Hiring Date - Job Posting Date). Let's assume 14 days.
        return 14.0;
    }
}