package com.hireconnect.profile.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hireconnect.profile.entity.CandidateProfile;

public interface ProfileRepository extends JpaRepository<CandidateProfile, Long> {

    Optional<CandidateProfile> findByEmail(String email);
}