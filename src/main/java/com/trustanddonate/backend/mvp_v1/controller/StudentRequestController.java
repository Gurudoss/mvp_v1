package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentRequestController {

    private final StudentRequestService service;
    private final CurrentUserService currentUserService;

    public StudentRequestController(
            StudentRequestService service,
            CurrentUserService currentUserService
    ) {
        this.service = service;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/request")
    public ResponseEntity<?> create(@RequestBody CreateRequestDto dto) {
        User student = currentUserService.getCurrentUser();
        return ResponseEntity.ok(service.create(student, dto));
    }

    @GetMapping("/requests")
    public ResponseEntity<?> myRequests() {
        User student = currentUserService.getCurrentUser();
        return ResponseEntity.ok(service.getMyRequests(student));
    }

    @GetMapping("/request/{id}")
    public ResponseEntity<?> myRequest(@PathVariable Long id) {
        User student = currentUserService.getCurrentUser();
        return ResponseEntity.ok(service.getMyRequestById(id, student));
    }
}
