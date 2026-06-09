package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.response.StudentProfileResponse;
import com.trustanddonate.backend.mvp_v1.dto.StudentProfileDto;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.StudentProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/student/profile")
@PreAuthorize("hasRole('STUDENT')")
public class StudentProfileController {

    private final StudentProfileService service;
    private final CurrentUserService currentUserService;

    public StudentProfileController(StudentProfileService service, CurrentUserService currentUserService) {
        this.service = service;
        this.currentUserService = currentUserService;
    }

    // ✅ CREATE OR UPDATE PROFILE
    // Frontend sends: { fullName, phoneNumber, collegeName, course, city, state }
    @PostMapping
    public ResponseEntity<?> createOrUpdate(@RequestBody StudentProfileDto request) {
        String email = currentUserService.getCurrentUser().getEmail();
        service.createOrUpdateProfile(
                email,
                request
        );
        return ResponseEntity.ok(Map.of("message", "Profile saved successfully"));
    }
    

    // ✅ GET MY PROFILE — frontend checks profile.fullName to decide redirect
    @GetMapping("/me")
    public ResponseEntity<StudentProfileResponse> me() {
        String email = currentUserService.getCurrentUser().getEmail();
        return ResponseEntity.ok(service.getMyProfile(email));
    }
}