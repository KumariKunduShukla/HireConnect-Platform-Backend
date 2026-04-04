package com.hireconnect.auth.service;

import com.hireconnect.auth.entity.User;

public interface AuthService {
    
	// Used for registration
    User register(User user);
    
    // Used for login
    String login(String email, String password);
    
    // used for logout
    void logout(String token);
    
    // delete by used id
    void deleteUserById(Long id);
    
    // Used to validate the token
    boolean validateToken(String token);

    // Used to refresh the token
    String refreshToken(String token);
    
    // get by email id 
    User getByEmail(String email);
}

/*
This interface defines all authentication operations.
It includes register, login, logout and token-related methods.
Implemented by AuthServiceImpl.
*/