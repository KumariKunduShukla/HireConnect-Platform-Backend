package com.hireconnect.auth.dto;

import lombok.Data;

/**
 * Login request DTO.
 * Accepts { "email": "...", "password": "..." }
 * Frontend must send "password" key, NOT "passwordHash".
 */
@Data
public class LoginRequestDTO {
    private String email;
    private String password;
}