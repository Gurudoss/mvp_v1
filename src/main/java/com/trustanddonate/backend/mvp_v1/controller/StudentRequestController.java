package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student")
public class StudentRequestController {

    private final StudentRequestService service;
    private final UserRepository userRepo;

    public StudentRequestController(StudentRequestService service, UserRepository userRepo) {
        this.service = service;
        this.userRepo = userRepo;
    }

    @PostMapping("/request")
    public ResponseEntity<?> create(Authentication auth, @RequestBody CreateRequestDto dto) {
        // For now, auth.getName() = email (works with our setup)
        User student = userRepo.findAll().get(0); // TEMP for MVP
        return ResponseEntity.ok(service.create(student, dto));
    }
}
