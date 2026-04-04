package com.hireconnect.auth.dto;

import lombok.Data;

@Data
public class LoginRequest {
	
	private String email;
	private String password;

}

/*
This class is used to take login input from user.
It contains email and password fields.
Sent from client during login request.
*/
