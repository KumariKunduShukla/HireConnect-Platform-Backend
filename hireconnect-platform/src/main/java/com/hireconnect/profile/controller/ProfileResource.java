package com.hireconnect.profile.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hireconnect.profile.entity.CandidateProfile;
import com.hireconnect.profile.entity.RecruiterProfile;
import com.hireconnect.profile.service.ProfileService;

@RestController
@RequestMapping("/profile")
public class ProfileResource {

    private final ProfileService service;

    public ProfileResource(ProfileService service) {
        this.service = service;
    }

    @PostMapping("/candidate")
    public ResponseEntity<CandidateProfile> addCandidate(@RequestBody CandidateProfile profile) {
        return ResponseEntity.ok(service.addCandidateProfile(profile));
    }
    
    @PostMapping("/recruiter")
    public ResponseEntity<RecruiterProfile> addRecruiter(@RequestBody RecruiterProfile profile) {
        return ResponseEntity.ok(service.addRecruiterProfile(profile));
    }
    
    @GetMapping("/getByEmail")
    public ResponseEntity<Object> getByEmail(@RequestParam String email) {
        return ResponseEntity.ok(service.getProfileByEmail(email));
    }
    
    @GetMapping("/getById")
    public ResponseEntity<Object> getById(@RequestParam Long id) {
        return ResponseEntity.ok(service.getProfileById(id));
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<Object>> getAll() {
        List<Object> list = service.getAllProfiles();
        return ResponseEntity.ok(list);
    }    
    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(
            @RequestParam Long id,
            @RequestParam String type,
            @RequestBody Object profile) {

        return ResponseEntity.ok(service.updateProfile(id, profile, type));
    }
    
    @DeleteMapping("/delete")
    public ResponseEntity<String> delete(@RequestParam Long id, @RequestParam String type) {
        service.deleteProfile(id, type);
        return ResponseEntity.ok("Deleted successfully");
    }
}