package com.hireconnect.interview.service;

import com.hireconnect.interview.entity.Interview;
import com.hireconnect.interview.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InterviewServiceImpl implements InterviewService {

    @Autowired
    private InterviewRepository itvRepo;

    // Sets initial status to 'Scheduled' and saves the new slot
    @Override
    public Interview scheduleInterview(Interview interview) {
        interview.setStatus("Scheduled");
        return itvRepo.save(interview);
    }

    // Changes status to 'Confirmed' when the candidate accepts
    @Override
    public String confirmInterview(int id) {
        Interview itv = itvRepo.findById(id).orElseThrow(() -> new RuntimeException("Interview not found"));
        itv.setStatus("Confirmed");
        itvRepo.save(itv);
        return "Interview has been confirmed by the candidate.";
    }

    // Updates the time and changes status to 'Rescheduled'
    @Override
    public Interview rescheduleInterview(int id, LocalDateTime newTime) {
        Interview itv = itvRepo.findById(id).orElseThrow(() -> new RuntimeException("Interview not found"));
        itv.setScheduledAt(newTime);
        itv.setStatus("Rescheduled");
        return itvRepo.save(itv);
    }

    // Simply deletes the record if the interview is cancelled
    @Override
    public void cancelInterview(int id) {
        itvRepo.deleteById(id);
    }

    @Override
    public List<Interview> getByApplication(int applicationId) {
        // This must return the result of the query
        return itvRepo.findByApplicationId(applicationId);
    }
    
    @Override
    public List<Interview> getByStatus(String status) {
        // Corrected: Now calls the repository
        return itvRepo.findByStatus(status);
    }
    
    @Override
    public Optional<Interview> getById(int id) {
        // Corrected: Now finds the interview by its Primary Key
        return itvRepo.findById(id);
    }
}