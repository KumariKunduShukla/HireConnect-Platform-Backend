package com.hireconnect.interview.service;

import com.hireconnect.interview.entity.Interview;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * This interface defines the 'Business Contract' for the Interview Module.
 * It ensures all interview-related logic follows the class diagram requirements.
 */
public interface InterviewService {

    // Creates a new interview slot 
    Interview scheduleInterview(Interview interview);

    // Candidate accepts the slot )
    String confirmInterview(int id);

    // Changes the date/time
    Interview rescheduleInterview(int id, LocalDateTime newTime);

    // Removes the interview from the system
    void cancelInterview(int id);

    // Returns all interview rounds for a specific Application ID (UC4)
    List<Interview> getByApplication(int applicationId);

    // Returns interviews based on their current stage 
    List<Interview> getByStatus(String status);

    // Fetches a single interview by its unique ID
    Optional<Interview> getById(int id);
}