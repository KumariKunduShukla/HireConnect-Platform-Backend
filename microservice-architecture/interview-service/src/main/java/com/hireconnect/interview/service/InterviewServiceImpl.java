package com.hireconnect.interview.service;

import com.hireconnect.interview.entity.Interview;
import com.hireconnect.interview.repository.InterviewRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class InterviewServiceImpl implements InterviewService {

    @Autowired
    private InterviewRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    private void sendInterviewNotification(Interview interview, String type, String prefixMessage) {
        try {
            Map<?, ?> application = restTemplate.getForObject("http://application-service/api/applications/" + interview.getApplicationId(), Map.class);
            if (application == null || application.get("candidateId") == null || application.get("jobId") == null) return;
            
            int candidateId = Integer.parseInt(application.get("candidateId").toString());
            int jobId = Integer.parseInt(application.get("jobId").toString());

            String jobTitle = "a job";
            int recruiterId = 0;
            try {
                // FIXED: job-service maps to /api/jobs, not /api/v1/jobs
                Map<?, ?> job = restTemplate.getForObject("http://job-service/api/jobs/" + jobId, Map.class);
                if (job != null) {
                    if (job.get("title") != null) jobTitle = job.get("title").toString();
                    if (job.get("postedBy") != null) recruiterId = Integer.parseInt(job.get("postedBy").toString());
                    else if (job.get("recruiterId") != null) recruiterId = Integer.parseInt(job.get("recruiterId").toString());
                }
            } catch (Exception e) {
                log.warn("Could not fetch job info for job {}: {}", jobId, e.getMessage());
            }

            String messageBody = String.format("Job Title: %s|Scheduled At: %s|Mode: %s|Location: %s|Meet Link: %s|Notes: %s",
                    jobTitle, 
                    interview.getScheduledAt() != null ? interview.getScheduledAt().toString().replace("T", " ") : "TBD",
                    interview.getMode() != null ? interview.getMode() : "ONLINE",
                    interview.getLocation() != null ? interview.getLocation() : "N/A",
                    interview.getMeetLink() != null ? interview.getMeetLink() : "N/A",
                    interview.getNotes() != null && !interview.getNotes().isBlank() ? interview.getNotes() : "None");

            String candidateEmail = null;
            try {
                // Try to get profile
                Map<?, ?> profile = restTemplate.getForObject("http://profile-service/api/profiles/" + candidateId, Map.class);
                if (profile != null && profile.get("email") != null) {
                    candidateEmail = profile.get("email").toString();
                }
            } catch (Exception e) {
                log.warn("Could not fetch candidate profile: {}", e.getMessage());
            }

            // Fallback to auth-service if profile-service fails or doesn't have email
            if (candidateEmail == null || candidateEmail.isBlank()) {
                try {
                    candidateEmail = restTemplate.getForObject("http://auth-service/auth/users/" + candidateId + "/email", String.class);
                } catch (Exception e) {
                    log.warn("Could not fetch candidate email from auth-service: {}", e.getMessage());
                }
            }

            if (candidateEmail != null && !candidateEmail.isBlank()) {
                Map<String, Object> candidatePayload = Map.of(
                        "userId", candidateId,
                        "recipientEmail", candidateEmail,
                        "type", type,
                        "message", prefixMessage + "|" + messageBody
                );
                restTemplate.postForObject("http://notification-service/api/notifications/send", candidatePayload, String.class);
                log.info("Sent {} notification to candidate {}", type, candidateId);
            } else {
                log.warn("Cannot send notification: email not found for candidate {}", candidateId);
            }

            if (recruiterId > 0) {
                String recruiterEmail = null;
                try {
                    Map<?, ?> recruiterProfile = restTemplate.getForObject("http://profile-service/api/profiles/" + recruiterId, Map.class);
                    if (recruiterProfile != null && recruiterProfile.get("email") != null) recruiterEmail = recruiterProfile.get("email").toString();
                } catch (Exception e) {
                    log.warn("Could not fetch recruiter profile: {}", e.getMessage());
                }

                // Fallback to auth-service
                if (recruiterEmail == null || recruiterEmail.isBlank()) {
                    try {
                        recruiterEmail = restTemplate.getForObject("http://auth-service/auth/users/" + recruiterId + "/email", String.class);
                    } catch (Exception e) {
                        log.warn("Could not fetch recruiter email from auth-service: {}", e.getMessage());
                    }
                }

                if (recruiterEmail != null && !recruiterEmail.isBlank()) {
                    Map<String, Object> recruiterPayload = Map.of(
                            "userId", recruiterId,
                            "recipientEmail", recruiterEmail,
                            "type", type,
                            "message", prefixMessage + " (Candidate ID: " + candidateId + ")|" + messageBody
                    );
                    restTemplate.postForObject("http://notification-service/api/notifications/send", recruiterPayload, String.class);
                    log.info("Sent {} notification to recruiter {}", type, recruiterId);
                } else {
                    log.warn("Cannot send notification: email not found for recruiter {}", recruiterId);
                }
            }

        } catch (Exception e) {
            log.error("Failed to send interview notification: {}", e.getMessage());
        }
    }

    @Override
    public Interview scheduleInterview(Interview interview) {
        log.info("Scheduling interview for Application: {}", interview.getApplicationId());
        interview.setStatus("SCHEDULED");
        Interview saved = repository.save(interview);
        sendInterviewNotification(saved, "INTERVIEW_INVITE", "You have been invited for an interview!");
        return saved;
    }

    @Override
    public Interview confirmInterview(int id) {
        log.info("Confirming interview ID: {}", id);
        return repository.findById(id).map(i -> {
            i.setStatus("CONFIRMED");
            Interview saved = repository.save(i);
            sendInterviewNotification(saved, "INTERVIEW_UPDATE", "Your interview has been confirmed.");
            return saved;
        }).orElseThrow(() -> new RuntimeException("Interview not found"));
    }

    @Override
    public Interview rescheduleInterview(int id, LocalDateTime newTime) {
        log.info("Rescheduling interview ID: {} to {}", id, newTime);
        return repository.findById(id).map(i -> {
            i.setScheduledAt(newTime);
            i.setStatus("RESCHEDULED");
            Interview saved = repository.save(i);
            sendInterviewNotification(saved, "INTERVIEW_UPDATE", "Your interview has been rescheduled.");
            return saved;
        }).orElseThrow(() -> new RuntimeException("Interview not found"));
    }

    @Override
    public void cancelInterview(int id) {
        log.info("Cancelling interview ID: {}", id);
        repository.findById(id).ifPresent(i -> {
            i.setStatus("CANCELLED");
            Interview saved = repository.save(i);
            sendInterviewNotification(saved, "INTERVIEW_UPDATE", "Your interview has been cancelled.");
        });
    }

    @Override
    public List<Interview> getByApplication(int appId) {
        log.info("Fetching interviews for Application: {}", appId);
        return repository.findByApplicationId(appId);
    }
}