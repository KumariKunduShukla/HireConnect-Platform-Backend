package com.hireconnect.profile.service;

import com.hireconnect.profile.entity.CandidateProfile;
import com.hireconnect.profile.entity.RecruiterProfile;
import java.util.List;

public interface ProfileService {
    CandidateProfile addCandidateProfile(CandidateProfile profile);
    RecruiterProfile addRecruiterProfile(RecruiterProfile profile);
    Object getProfileByEmail(String email);
    Object getProfileById(Long id);
    List<Object> getAllProfiles();
    Object updateProfile(Long id, Object updatedProfile, String type);
    void deleteProfile(Long id, String type);
}