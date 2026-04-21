package com.hireconnect.auth.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenRequest {
    @NotBlank(message = "Token is missing")
    private String token;
}