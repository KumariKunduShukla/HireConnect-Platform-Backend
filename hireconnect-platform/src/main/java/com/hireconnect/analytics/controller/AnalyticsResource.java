package com.hireconnect.analytics.controller;

import com.hireconnect.analytics.entity.AnalyticsSummary;
import com.hireconnect.analytics.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * This class exposes all the analytical data to the outside world.
 * It follows the REST standards to provide recruiter and admin stats.
 */
@RestController
@RequestMapping("/analytics")
public class AnalyticsResource {

    @Autowired
    private AnalyticsService analyticsService;

    // --- RECRUITER LEVEL ENDPOINTS ---

    /**
     * Get full dashboard stats for a specific Recruiter.
     * Use this for the "Company Overview" page.
     */
    @GetMapping("/recruiter/{id}")
    public ResponseEntity<AnalyticsSummary> getRecruiterDashboard(@PathVariable int id) {
        // Calls the service to aggregate all job/app counts for this recruiter
        AnalyticsSummary summary = analyticsService.getPipelineStats(id);
        return ResponseEntity.ok(summary);
    }

    /**
     * Get the Success Ratio for a specific Job ID.
     * Helpful to see if a job description is attracting enough candidates.
     */
    @GetMapping("/job/{jobId}/view-ratio")
    public ResponseEntity<Double> getJobViewToApplyRatio(@PathVariable int jobId) {
        double ratio = analyticsService.getViewToApplyRatio(jobId);
        return ResponseEntity.ok(ratio);
    }

    /**
     * Get average time (in days) it takes to hire for a job.
     */
    @GetMapping("/job/{jobId}/time-to-hire")
    public ResponseEntity<Double> getTimeToHire(@PathVariable int jobId) {
        return ResponseEntity.ok(analyticsService.getTimeToHire(jobId));
    }

    // --- ADMIN LEVEL ENDPOINTS ---

    /**
     * Get Platform-wide stats (Total users, total jobs, etc.)
     * Only accessible by the Platform Admin.
     */
    @GetMapping("/admin/stats")
    public ResponseEntity<AnalyticsSummary> getPlatformWideStats() {
        return ResponseEntity.ok(analyticsService.getPlatformStats());
    }

    /**
     * Get Top Job Categories (e.g., Java, Python) for a Bar Chart.
     */
    @GetMapping("/admin/trending")
    public ResponseEntity<Map<String, Long>> getTrendingCategories() {
        return ResponseEntity.ok(analyticsService.getTopJobCategories());
    }
}