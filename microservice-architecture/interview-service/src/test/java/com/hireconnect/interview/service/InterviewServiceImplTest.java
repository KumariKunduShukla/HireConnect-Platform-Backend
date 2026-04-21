package com.hireconnect.interview.service;

import com.hireconnect.interview.entity.Interview;
import com.hireconnect.interview.repository.InterviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class InterviewServiceImplTest {

    @Mock
    private InterviewRepository repository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private InterviewServiceImpl service;

    @Test
    void scheduleInterview() {
        Interview i = new Interview();
        i.setApplicationId(1);
        when(repository.save(any())).thenReturn(i);

        when(restTemplate.getForObject(contains("application-service"), eq(Map.class)))
                .thenReturn(Map.of("candidateId", 10, "jobId", 20));
        when(restTemplate.getForObject(contains("job-service"), eq(Map.class)))
                .thenReturn(Map.of("title", "Dev"));
        when(restTemplate.getForObject(contains("profile-service"), eq(Map.class)))
                .thenReturn(Map.of("email", "test@test.com"));
        when(restTemplate.postForObject(contains("notification-service"), any(), eq(String.class)))
                .thenReturn("OK");

        Interview res = service.scheduleInterview(i);
        assertEquals("SCHEDULED", res.getStatus());
        verify(restTemplate, times(1)).postForObject(contains("notification-service"), any(), eq(String.class));
    }

    @Test
    void confirmInterview_Success() {
        Interview i = new Interview();
        i.setApplicationId(1);
        when(repository.findById(1)).thenReturn(Optional.of(i));
        when(repository.save(any())).thenReturn(i);

        when(restTemplate.getForObject(contains("application-service"), eq(Map.class)))
                .thenReturn(Map.of("candidateId", 10, "jobId", 20));
        when(restTemplate.getForObject(contains("profile-service"), eq(Map.class)))
                .thenThrow(new RuntimeException());
        when(restTemplate.getForObject(contains("auth-service"), eq(String.class)))
                .thenReturn("test@test.com");

        Interview res = service.confirmInterview(1);
        assertEquals("CONFIRMED", res.getStatus());
    }

    @Test
    void confirmInterview_NotFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.confirmInterview(1));
    }

    @Test
    void rescheduleInterview_Success() {
        Interview i = new Interview();
        when(repository.findById(1)).thenReturn(Optional.of(i));
        when(repository.save(any())).thenReturn(i);

        when(restTemplate.getForObject(contains("application-service"), eq(Map.class)))
                .thenReturn(Map.of("candidateId", 10, "jobId", 20));
        when(restTemplate.getForObject(contains("profile-service"), eq(Map.class)))
                .thenReturn(Map.of("email", "test@test.com"));

        LocalDateTime time = LocalDateTime.now();
        Interview res = service.rescheduleInterview(1, time);
        assertEquals("RESCHEDULED", res.getStatus());
        assertEquals(time, res.getScheduledAt());
    }

    @Test
    void rescheduleInterview_NotFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.rescheduleInterview(1, LocalDateTime.now()));
    }

    @Test
    void cancelInterview() {
        Interview i = new Interview();
        when(repository.findById(1)).thenReturn(Optional.of(i));
        when(repository.save(any())).thenReturn(i);

        when(restTemplate.getForObject(contains("application-service"), eq(Map.class)))
                .thenReturn(Map.of("candidateId", 10, "jobId", 20));
        when(restTemplate.getForObject(contains("profile-service"), eq(Map.class)))
                .thenReturn(Map.of("email", "test@test.com"));

        service.cancelInterview(1);
        assertEquals("CANCELLED", i.getStatus());
    }

    @Test
    void getByApplication() {
        when(repository.findByApplicationId(1)).thenReturn(List.of(new Interview()));
        assertEquals(1, service.getByApplication(1).size());
    }
}
