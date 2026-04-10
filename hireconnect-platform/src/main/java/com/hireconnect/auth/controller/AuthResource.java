package com.hireconnect.auth.controller;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hireconnect.auth.dto.LoginRequest;
import com.hireconnect.auth.dto.LoginResponse;
import com.hireconnect.auth.entity.User;
import com.hireconnect.auth.repository.UserRepository;
import com.hireconnect.auth.service.AuthService;
import com.hireconnect.auth.util.JwtUtil;

import java.io.IOException;
import java.net.URLEncoder;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/auth")
public class AuthResource {

    private final AuthService service;
    private final UserRepository repo;
    private final JwtUtil jwtUtil;

    public AuthResource(AuthService service, UserRepository repo, JwtUtil jwtUtil) {
        this.service = service;
        this.repo = repo;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody User user) {
        User saved = service.register(user);
        String token = jwtUtil.generateToken(saved.getEmail());
        return ResponseEntity.ok(LoginResponse.of(token, saved));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        String token = service.login(request.getEmail(), request.getPassword());
        User user = repo.findByEmail(request.getEmail()).orElseThrow();
        return ResponseEntity.ok(LoginResponse.of(token, user));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String token) {
        service.logout(token);
        return ResponseEntity.ok("Logged out");
    }

    @GetMapping("/validate")
    public ResponseEntity<Boolean> validate(@RequestParam String token) {
        return ResponseEntity.ok(service.validateToken(token));
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refresh(@RequestParam String token) {
        return ResponseEntity.ok(service.refreshToken(token));
    }
    
    @GetMapping("/getByEmail")
    public ResponseEntity<User> getByEmail(@RequestParam String email) {
        return ResponseEntity.ok(service.getByEmail(email));
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        service.deleteUserById(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    //  ADD THIS METHOD HERE (GITHUB LOGIN)
    @GetMapping("/github-success")
    public void githubLoginSuccess(Authentication authentication, HttpServletResponse response) throws IOException {

        String email = authentication.getName();

        User user = repo.findByEmail(email).orElse(null);

        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setName(email);
            user.setRole("CANDIDATE");

            user.setProvider("GITHUB");
            user.setCreatedAt(LocalDateTime.now());

            repo.save(user);
        }

        // Generate JWT
        String token = jwtUtil.generateToken(email);

        //  REDIRECT TO FRONTEND WITH TOKEN
        response.sendRedirect("http://localhost:3000/oauth-success?token=" + token 
        		  + "&userId=" + user.getId() + "&name=" + URLEncoder.encode(user.getName(), "UTF-8")
        		  + "&email=" + URLEncoder.encode(user.getEmail(), "UTF-8") + "&role=" + user.getRole());
    }
}

/*
 This controller handles authentication APIs.
 It supports normal login and GitHub OAuth login.
 After GitHub login, JWT token is generated for secured access.
*/

