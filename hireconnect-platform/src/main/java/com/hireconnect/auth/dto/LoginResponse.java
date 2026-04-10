package com.hireconnect.auth.dto;

import com.hireconnect.auth.entity.User;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private UserDTO user;

    @Data
    @AllArgsConstructor
    public static class UserDTO {
        private Long userId;  // frontend uses user.userId everywhere
        private String name;
        private String email;
        private String role;
        private String provider;
    }

    public static LoginResponse of(String token, User user) {
        return new LoginResponse(token,
            new UserDTO(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getProvider()));
    }
}