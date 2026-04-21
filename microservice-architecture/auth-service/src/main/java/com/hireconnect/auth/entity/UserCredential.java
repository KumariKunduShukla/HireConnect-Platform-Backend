package com.hireconnect.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_credentials")
public class UserCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Please provide a valid email address")
    @Column(unique = true, nullable = false)
    private String email;

    // No @Pattern/@Size here — hash won't match password regex
    @Column(name = "password_hash")
    private String password;

    @NotBlank(message = "Role cannot be empty")
    @Column(nullable = false)
    private String role;

    private String provider = "LOCAL";

    // NEW: tracks recruiter approval state
    // Values: ACTIVE, PENDING_APPROVAL, REJECTED
    @Column(nullable = false)
    private String status = "ACTIVE";

    private LocalDateTime createdAt;

    @Column(length = 6)
    private String otp;

    private LocalDateTime otpExpiresAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}