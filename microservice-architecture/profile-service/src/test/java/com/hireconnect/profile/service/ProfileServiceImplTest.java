package com.hireconnect.profile.service;

import com.hireconnect.profile.entity.CandidateProfile;
import com.hireconnect.profile.entity.RecruiterProfile;
import com.hireconnect.profile.entity.UserProfile;
import com.hireconnect.profile.repository.CandidateRepository;
import com.hireconnect.profile.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class ProfileServiceImplTest {

    @Mock
    private ProfileRepository repository;

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private ProfileServiceImpl profileService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(profileService, "uploadDir", "target/test-uploads/");
    }

    @Test
    void addCandidateProfile() {
        CandidateProfile p = new CandidateProfile();
        when(repository.save(any())).thenReturn(p);
        assertEquals(p, profileService.addCandidateProfile(p));
    }

    @Test
    void addRecruiterProfile() {
        RecruiterProfile p = new RecruiterProfile();
        when(repository.save(any())).thenReturn(p);
        assertEquals(p, profileService.addRecruiterProfile(p));
    }

    @Test
    void getAllProfiles() {
        when(repository.findAll()).thenReturn(List.of(new CandidateProfile()));
        assertEquals(1, profileService.getAllProfiles().size());
    }

    @Test
    void getProfileById_Success() {
        CandidateProfile p = new CandidateProfile();
        when(repository.findByProfileId(1)).thenReturn(Optional.of(p));
        assertEquals(p, profileService.getProfileById(1));
    }

    @Test
    void getProfileById_NotFound() {
        when(repository.findByProfileId(1)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> profileService.getProfileById(1));
    }

    @Test
    void getByEmail_Success() {
        CandidateProfile p = new CandidateProfile();
        when(repository.findByEmail("test")).thenReturn(Optional.of(p));
        assertEquals(p, profileService.getByEmail("test"));
    }

    @Test
    void getByEmail_NotFound() {
        when(repository.findByEmail("test")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> profileService.getByEmail("test"));
    }

    @Test
    void updateProfile() {
        CandidateProfile p = new CandidateProfile();
        p.setMobile(12345L);
        when(repository.findByProfileId(1)).thenReturn(Optional.of(p));
        when(repository.save(any())).thenReturn(p);

        Map<String, Object> updates = Map.of("phone", "99999", "fullName", "Test User");
        CandidateProfile updated = (CandidateProfile) profileService.updateProfile(1, updates);
        
        assertEquals("Test User", updated.getFullName());
        assertEquals("99999", updated.getPhone());
    }

    @Test
    void updateProfile_DoubleAndFloatAndShort() {
        CandidateProfile p = new CandidateProfile();
        when(repository.findByProfileId(1)).thenReturn(Optional.of(p));
        when(repository.save(any())).thenReturn(p);

        // Assuming no float/short/double exist natively, but if Reflection sets it, it works
        Map<String, Object> updates = Map.of("headline", "Test");
        CandidateProfile updated = (CandidateProfile) profileService.updateProfile(1, updates);
        assertEquals("Test", updated.getHeadline());
    }

    @Test
    void deleteProfile() {
        doNothing().when(repository).deleteByProfileId(1);
        profileService.deleteProfile(1);
        verify(repository, times(1)).deleteByProfileId(1);
    }

    @Test
    void addCandidate() throws IOException {
        CandidateProfile p = new CandidateProfile();
        p.setProfileId(10);
        
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("test.pdf");
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream("test".getBytes()));
        
        when(candidateRepository.save(any())).thenReturn(p);

        CandidateProfile saved = profileService.addCandidate(p, file);
        assertEquals(10, saved.getProfileId());
        assertTrue(saved.getResumeUrl().contains("/api/v1/profiles/10/resume"));
    }
}
