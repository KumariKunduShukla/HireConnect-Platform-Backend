package com.hireconnect.profile.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long profileId;

    private String fullName;
    private String email;
    private Long mobile;
    private LocalDate dob;
    private String gender;

    @ElementCollection
    private List<String> skills;

    private int experience;
    private String resumeUrl;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Address> addresses;
}