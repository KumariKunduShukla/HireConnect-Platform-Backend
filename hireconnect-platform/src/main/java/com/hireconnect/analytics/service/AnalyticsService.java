package com.hireconnect.analytics.service;

import com.hireconnect.analytics.entity.AnalyticsSummary;
import java.util.Map;

public interface AnalyticsService {
	
    // Basic counting for a single job
    int getJobViewCount(int jobId);
    int getAppCountByJob(int jobId);
    
    // Calculated percentages and averages
    double getViewToApplyRatio(int jobId);
    double getTimeToHire(int jobId);
    
    // Complete dashboard data for a Recruiter
    AnalyticsSummary getPipelineStats(int recruiterId);
    
    // Complete dashboard data for the Platform Admin
    AnalyticsSummary getPlatformStats();
    
    // For the "Trending Jobs" chart
    Map<String, Long> getTopJobCategories();
}