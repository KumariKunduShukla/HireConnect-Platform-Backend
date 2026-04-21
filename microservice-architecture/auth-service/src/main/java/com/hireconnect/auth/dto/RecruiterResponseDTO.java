package com.hireconnect.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Safe DTO for returning recruiter info to admin.
 * Never exposes the password hash.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecruiterResponseDTO {
    private int userId;
    private String email;
    private String status;
    private LocalDateTime createdAt;
}