package com.hireconnect.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String password;

    private String role;

    private String provider; // Local / Github

    private LocalDateTime createdAt;
}      


/*
This class represents user data stored in database.
It contains user details like name, email, password and role.
Used for authentication and authorization.
*/