package com.hireconnect.profile.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireconnect.profile.entity.CandidateProfile;
import com.hireconnect.profile.entity.RecruiterProfile;
import com.hireconnect.profile.repository.ProfileRepository;
import com.hireconnect.profile.repository.RecruiterRepository;

import jakarta.transaction.Transactional;

@Service
public class ProfileServiceImpl implements ProfileService {

    /*
     * We use constructor-based injection for our repositories.
     * This ensures that the service cannot be created without its dependencies,
     * making the code more robust and easier to unit test.
     */
    private final ProfileRepository repo;
    private final RecruiterRepository recruiterRepo;

    @Autowired
    private ObjectMapper objectMapper; // Helper to convert JSON/Map data into Java Objects

    public ProfileServiceImpl(ProfileRepository repo, RecruiterRepository recruiterRepo) {
        this.repo = repo;
        this.recruiterRepo = recruiterRepo;
    }

    /*
     * Method: addCandidateProfile
     * Logic: Before saving, we check if the email is already registered.
     * This prevents duplicate candidate accounts in the database.
     */
    @Override
    public CandidateProfile addCandidateProfile(CandidateProfile profile) {
        if (repo.findByEmail(profile.getEmail()).isPresent()) {
            throw new RuntimeException("Validation Error: Candidate email already exists.");
        }
        return repo.save(profile);
    }

    /*
     * Method: addRecruiterProfile
     * Logic: Similar to candidates, we verify the recruiter's email uniqueness.
     * If valid, it persists the recruiter and their company details.
     */
    @Override
    public RecruiterProfile addRecruiterProfile(RecruiterProfile profile) {
        if (recruiterRepo.findByEmail(profile.getEmail()).isPresent()) {
            throw new RuntimeException("Validation Error: Recruiter email already exists.");
        }
        return recruiterRepo.save(profile);
    }

    /*
     * Method: getProfileByEmail
     * Logic: This is a polymorphic search. We look in the Candidate table first;
     * if not found, we check the Recruiter table. This allows a single search 
     * bar to find any user by their email address.
     */
    @Override
    public Object getProfileByEmail(String email) {
        Optional<CandidateProfile> candidate = repo.findByEmail(email);
        if (candidate.isPresent()) return candidate.get();

        Optional<RecruiterProfile> recruiter = recruiterRepo.findByEmail(email);
        if (recruiter.isPresent()) return recruiter.get();

        throw new RuntimeException("Search Error: No profile found with email: " + email);
    }

    /*
     * Method: getProfileById
     * Logic: Searches for a specific user using their primary key (ID).
     * It checks both user types to return the correct profile object.
     */
    @Override
    public Object getProfileById(Long id) {
        Optional<CandidateProfile> candidate = repo.findById(id);
        if (candidate.isPresent()) return candidate.get();

        Optional<RecruiterProfile> recruiter = recruiterRepo.findById(id);
        if (recruiter.isPresent()) return recruiter.get();

        throw new RuntimeException("Search Error: Profile ID " + id + " not found.");
    }

    /*
     * Method: getAllProfiles
     * Logic: Combines data from two different tables into one list.
     * We fetch all candidates and all recruiters, then merge them into 
     * a generic List<Object> for an "All Users" view.
     */
    @Override
    public List<Object> getAllProfiles() {
        List<Object> allProfiles = new ArrayList<>();
        allProfiles.addAll(repo.findAll());
        allProfiles.addAll(recruiterRepo.findAll());
        return allProfiles;
    }

    /*
     * Method: updateProfile
     * Logic: We use the 'type' parameter to determine which repository to use.
     * The ObjectMapper handles the conversion of the incoming raw data.
     * We then update specific fields to maintain data integrity.
     */
    @Override
    @Transactional
    public Object updateProfile(Long id, Object updatedProfile, String type) {
        if (type.equalsIgnoreCase("candidate")) {
            CandidateProfile existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Update Error: Candidate not found."));

            CandidateProfile updated = objectMapper.convertValue(updatedProfile, CandidateProfile.class);
            
            existing.setFullName(updated.getFullName());
            existing.setMobile(updated.getMobile());
            existing.setDob(updated.getDob());
            existing.setGender(updated.getGender());
            existing.setSkills(updated.getSkills());
            existing.setResumeUrl(updated.getResumeUrl());
            existing.setAddresses(updated.getAddresses());

            return repo.save(existing);
        } 
        
        if (type.equalsIgnoreCase("recruiter")) {
            RecruiterProfile existing = recruiterRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Update Error: Recruiter not found."));

            RecruiterProfile updated = objectMapper.convertValue(updatedProfile, RecruiterProfile.class);

            existing.setFullName(updated.getFullName());
            existing.setCompanyName(updated.getCompanyName());
            existing.setCompanySize(updated.getCompanySize());
            existing.setIndustry(updated.getIndustry());
            existing.setWebsite(updated.getWebsite());

            return recruiterRepo.save(existing);
        }
        throw new RuntimeException("Update Error: Invalid profile type.");
    }

    /*
     * Method: deleteProfile
     * Logic: Permanently removes a user record from the database.
     * The @Transactional annotation ensures that the deletion is 
     * safely committed to the database.
     */
    @Override
    @Transactional
    public void deleteProfile(Long id, String type) {
        if (type.equalsIgnoreCase("candidate")) {
            repo.deleteById(id); 
        } else if (type.equalsIgnoreCase("recruiter")) {
            recruiterRepo.deleteById(id);
        } else {
            throw new RuntimeException("Delete Error: Invalid profile type.");
        }
    }
}