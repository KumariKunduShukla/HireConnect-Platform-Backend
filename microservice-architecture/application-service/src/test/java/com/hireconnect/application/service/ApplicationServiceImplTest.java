package com.hireconnect.application.service;

import com.hireconnect.application.entity.Application;
import com.hireconnect.application.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class ApplicationServiceImplTest {

    @Mock
    private ApplicationRepository repository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ApplicationServiceImpl service;

    @Test
    void submitApplication_Success() {
        Application app = new Application();
        app.setJobId(1);
        app.setCandidateId(10);
        
        when(repository.findFirstByJobIdAndCandidateId(1, 10)).thenReturn(Optional.empty());
        when(repository.save(any())).thenReturn(app);

        // Mock email fetching
        when(restTemplate.getForObject(contains("profile-service"), eq(Map.class)))
                .thenReturn(Map.of("email", "candidate@test.com"));
        when(restTemplate.getForObject(contains("job-service"), eq(Map.class)))
                .thenReturn(Map.of("title", "Dev", "postedBy", 20));

        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenReturn("OK");

        Application res = service.submitApplication(app);
        assertEquals(1, res.getJobId());
        
        // 2 notifications should be sent: candidate and recruiter
        verify(restTemplate, times(2)).postForObject(contains("notification-service"), any(), eq(String.class));
    }

    @Test
    void submitApplication_Duplicate() {
        Application app = new Application();
        app.setJobId(1);
        app.setCandidateId(10);
        
        when(repository.findFirstByJobIdAndCandidateId(1, 10)).thenReturn(Optional.of(app));

        assertThrows(RuntimeException.class, () -> service.submitApplication(app));
    }

    @Test
    void getByCandidate() {
        when(repository.findByCandidateId(1)).thenReturn(List.of(new Application()));
        assertEquals(1, service.getByCandidate(1).size());
    }

    @Test
    void getByJob() {
        when(repository.findByJobId(1)).thenReturn(List.of(new Application()));
        assertEquals(1, service.getByJob(1).size());
    }

    @Test
    void updateStatus_Success() {
        Application app = new Application();
        app.setCandidateId(1);
        app.setJobId(2);
        when(repository.findById(1)).thenReturn(Optional.of(app));
        when(repository.save(any())).thenReturn(app);

        // Fallback auth service email mock
        when(restTemplate.getForObject(contains("profile-service"), eq(Map.class))).thenThrow(new RuntimeException());
        when(restTemplate.getForObject(contains("auth-service"), eq(String.class))).thenReturn("test@test.com");

        Application res = service.updateStatus(1, "Accepted");
        assertEquals("Accepted", res.getStatus());
        verify(restTemplate, times(1)).postForObject(contains("notification-service"), any(), eq(String.class));
    }

    @Test
    void updateStatus_NotFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.updateStatus(1, "Accepted"));
    }

    @Test
    void withdrawApplication() {
        Application app = new Application();
        when(repository.findById(1)).thenReturn(Optional.of(app));
        when(repository.save(any())).thenReturn(app);

        service.withdrawApplication(1);
        assertEquals("Withdrawn", app.getStatus());
    }

    @Test
    void getById() {
        when(repository.findById(1)).thenReturn(Optional.of(new Application()));
        assertTrue(service.getById(1).isPresent());
    }

    @Test
    void countByJobId() {
        when(repository.countByJobId(1)).thenReturn(5);
        assertEquals(5, service.countByJobId(1));
    }

    @Test
    void getAllApplications() {
        when(repository.findAll()).thenReturn(List.of(new Application()));
        assertEquals(1, service.getAllApplications().size());
    }
}
