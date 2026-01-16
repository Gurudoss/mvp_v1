package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student")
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
    public ResponseEntity<?> create(
            @RequestBody CreateRequestDto dto
    ) {
        return ResponseEntity.ok(
                service.create(
                        currentUserService.getCurrentUser(),
                        dto
                )
        );
    }
}
