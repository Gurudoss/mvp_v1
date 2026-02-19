package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.request.CreateProfileRequest;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentProfileResponse;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.StudentProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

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

    // CREATE PROFILE
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateProfileRequest req) {

        String email = currentUserService.getCurrentUser().getEmail();

        service.createProfile(
                email,
                req.getFullName(),
                req.getCollegeName(),
                req.getCourse(),
                req.getYearOfStudy(),
                req.getPhoneNumber(),
                req.getCollegeUpiId(),
                req.getCollegeBankAccountDetails()
        );

        return ResponseEntity.ok(
                java.util.Map.of("message", "Profile created"));
    }

    // GET MY PROFILE
    @GetMapping("/me")
    public ResponseEntity<StudentProfileResponse> me() {

        String email = currentUserService.getCurrentUser().getEmail();

        return ResponseEntity.ok(service.getMyProfile(email));
    }

}
