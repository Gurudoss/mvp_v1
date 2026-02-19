package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.request.CreateProfileRequest;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentProfileResponse;
import com.trustanddonate.backend.mvp_v1.service.StudentProfileService;
import com.trustanddonate.backend.mvp_v1.model.User;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/student/profile")
@PreAuthorize("hasRole('STUDENT')")
public class StudentProfileController {

    private final StudentProfileService service;

    public StudentProfileController(StudentProfileService service) {
        this.service = service;
    }

    // CREATE PROFILE
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateProfileRequest req,
                                         Authentication authentication) {

        String email = authentication.getName();

        service.createProfile(
                email,
                req.getFullName(),
                req.getCollegeName(),
                req.getCourse(),
                req.getYearOfStudy(),
                req.getPhoneNumber()
        );

        return ResponseEntity.ok(
            java.util.Map.of("message", "Profile created"));
    }

    // GET MY PROFILE
    @GetMapping("/me")
public ResponseEntity<StudentProfileResponse> me(Authentication authentication) {

    String email = authentication.getName();

    return ResponseEntity.ok(service.getMyProfile(email));
}

}
