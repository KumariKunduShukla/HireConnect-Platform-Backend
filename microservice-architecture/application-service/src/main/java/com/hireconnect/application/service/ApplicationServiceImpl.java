package com.hireconnect.application.service;

import com.hireconnect.application.entity.Application;
import com.hireconnect.application.repository.ApplicationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    private void sendNotification(int userId, String email, String type, String message) {
        if (email == null || email.isBlank()) {
            log.warn("Cannot send notification: Email is missing for user {}", userId);
            return;
        }
        try {
            Map<String, Object> payload = Map.of(
                    "userId", userId,
                    "recipientEmail", email,
                    "type", type,
                    "message", message
            );
            restTemplate.postForObject("http://notification-service/api/notifications/send", payload, String.class);
            log.info("Sent {} notification to user {}", type, userId);
        } catch (Exception e) {
            log.error("Failed to send notification to user {}: {}", userId, e.getMessage());
        }
    }

    private String getEmailFromProfile(int userId) {
        try {
            Map<?, ?> profile = restTemplate.getForObject("http://profile-service/api/profiles/" + userId, Map.class);
            if (profile != null && profile.get("email") != null) {
                return profile.get("email").toString();
            }
        } catch (Exception e) {
            log.warn("Could not fetch profile for user {}: {}", userId, e.getMessage());
        }
        
        // Fallback to auth-service if profile doesn't exist
        try {
            String email = restTemplate.getForObject("http://auth-service/auth/users/" + userId + "/email", String.class);
            if (email != null && !email.isBlank()) {
                return email;
            }
        } catch (Exception e) {
            log.warn("Could not fetch email from auth-service for user {}: {}", userId, e.getMessage());
        }
        return null;
    }

    private Map<?, ?> getJobDetails(int jobId) {
        try {
            return restTemplate.getForObject("http://job-service/api/jobs/id/" + jobId, Map.class);
        } catch (Exception e) {
            log.warn("Could not fetch job {}: {}", jobId, e.getMessage());
        }
        return null;
    }

    @Override
    public Application submitApplication(Application application) {
        log.info("Attempting to submit application for Candidate {} to Job {}", 
                 application.getCandidateId(), application.getJobId());
        
        // Business Logic: Prevent duplicate applications
        Optional<Application> existing = repository.findFirstByJobIdAndCandidateId(
                application.getJobId(), application.getCandidateId());
        
        if (existing.isPresent()) {
            log.warn("Candidate {} already applied for Job {}", 
                     application.getCandidateId(), application.getJobId());
            throw new RuntimeException("You have already applied for this job.");
        }

        Application saved = repository.save(application);
        log.info("Successfully submitted application with ID: {}", saved.getApplicationId());

        // Notification Logic
        String candidateEmail = getEmailFromProfile(application.getCandidateId());
        Map<?, ?> job = getJobDetails(application.getJobId());
        String jobTitle = job != null && job.get("title") != null ? job.get("title").toString() : "Job #" + application.getJobId();
        
        if (candidateEmail != null) {
            sendNotification(application.getCandidateId(), candidateEmail, "APPLICATION_SUBMITTED",
                    "Your application for " + jobTitle + " has been successfully submitted. You will be notified of any updates.");
        }

        if (job != null) {
            Object recruiterObj = job.get("postedBy");
            if (recruiterObj == null) {
                recruiterObj = job.get("recruiterId");
            }
            if (recruiterObj != null) {
                try {
                    int recruiterId = Integer.parseInt(recruiterObj.toString());
                    String recruiterEmail = getEmailFromProfile(recruiterId);
                    if (recruiterEmail != null) {
                        sendNotification(recruiterId, recruiterEmail, "NEW_APPLICATION",
                                "A new candidate has applied for your job posting: " + jobTitle + ". Please log in to review their application.");
                    }
                } catch (NumberFormatException e) {
                    log.warn("Invalid recruiter ID format: {}", recruiterObj);
                }
            }
        }

        return saved;
    }

    @Override
    public List<Application> getByCandidate(int candidateId) {
        log.info("Fetching all applications for Candidate ID: {}", candidateId);
        return repository.findByCandidateId(candidateId);
    }

    @Override
    public List<Application> getByJob(int jobId) {
        log.info("Fetching all applications for Job ID: {}", jobId);
        return repository.findByJobId(jobId);
    }

    @Override
    public Application updateStatus(int applicationId, String status) {
        log.info("Updating status of application {} to '{}'", applicationId, status);
        
        return repository.findById(applicationId).map(app -> {
            app.setStatus(status);
            Application updated = repository.save(app);
            log.info("Successfully updated status for application {}", applicationId);

            // Notify candidate of status change
            String candidateEmail = getEmailFromProfile(updated.getCandidateId());
            Map<?, ?> job = getJobDetails(updated.getJobId());
            String jobTitle = job != null && job.get("title") != null ? job.get("title").toString() : "Job #" + updated.getJobId();

            if (candidateEmail != null) {
                if ("Offered".equalsIgnoreCase(status) || "Offer".equalsIgnoreCase(status)) {
                    sendNotification(updated.getCandidateId(), candidateEmail, "OFFER_RECEIVED",
                            "Congratulations! You have received an offer for the " + jobTitle + " role. Please log into your dashboard to view the details and next steps.");
                } else {
                    sendNotification(updated.getCandidateId(), candidateEmail, "STATUS_UPDATE",
                            "The status of your application for " + jobTitle + " has been updated to: " + status + ".");
                }
            }

            return updated;
        }).orElseThrow(() -> {
            log.error("Failed to update: Application {} not found", applicationId);
            return new RuntimeException("Application not found");
        });
    }

    @Override
    public void withdrawApplication(int applicationId) {
        log.info("Attempting to withdraw application ID: {}", applicationId);
        // Instead of deleting, we change status to "Withdrawn" to keep a historical record
        updateStatus(applicationId, "Withdrawn");
        log.info("Application {} successfully withdrawn", applicationId);
    }

    @Override
    public Optional<Application> getById(int applicationId) {
        log.info("Fetching application details for ID: {}", applicationId);
        return repository.findById(applicationId);
    }

    @Override
    public int countByJobId(int jobId) {
        log.info("Counting total applications for Job ID: {}", jobId);
        return repository.countByJobId(jobId);
    }

    @Override
    public List<Application> getAllApplications() {
        log.info("Fetching all applications");
        return repository.findAll();
    }
}