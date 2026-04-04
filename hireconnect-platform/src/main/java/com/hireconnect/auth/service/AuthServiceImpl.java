package com.hireconnect.auth.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.hireconnect.auth.entity.User;
import com.hireconnect.auth.repository.UserRepository;
import com.hireconnect.auth.util.JwtUtil;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository repo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder;

    public AuthServiceImpl(UserRepository repo, JwtUtil jwtUtil, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    @Override
    public User register(User user) {

        // Checking if user already exists
        if (repo.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        // Role validation
        if (!user.getRole().equals("CANDIDATE") && !user.getRole().equals("RECRUITER")) {
            throw new RuntimeException("Invalid role. Only CANDIDATE or RECRUITER allowed");
        }

        // Encrypt password
        user.setPassword(encoder.encode(user.getPassword()));
        
        user.setProvider("LOCAL"); // login type
        user.setCreatedAt(LocalDateTime.now()); // account creation time

        return repo.save(user);
    }

    @Override
    public String login(String email, String password) {

        User user = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Match encrypted password
        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Generate JWT
        return jwtUtil.generateToken(email);
    }

    @Override
    public void logout(String token) {
        // Stateless → no server-side logout needed
    }

    @Override
    public boolean validateToken(String token) {
        try {
            jwtUtil.validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void deleteUserById(Long id) {

        if (!repo.existsById(id)) {
            throw new RuntimeException("User not found");
        }

        repo.deleteById(id);
    }

    @Override
    public String refreshToken(String token) {

        String email = jwtUtil.extractEmail(token);

        return jwtUtil.generateToken(email);
    }

    @Override
    public User getByEmail(String email) {

        return repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

/*
This class handles all authentication operations.
It supports user registration, login and JWT token management.
Password is encrypted using BCrypt and provider tracks login type.
*/