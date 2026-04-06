package com.hireconnect.profile.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hireconnect.profile.entity.RecruiterProfile;

public interface RecruiterRepository extends JpaRepository<RecruiterProfile, Long> {

    Optional<RecruiterProfile> findByEmail(String email);
}