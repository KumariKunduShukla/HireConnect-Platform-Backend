package com.hireconnect.auth.repository;

import com.hireconnect.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Check if user exists by email
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}

/*
This repository extends JpaRepository to handle database operations.
Custom methods like findByEmail are added for specific use cases.
*/