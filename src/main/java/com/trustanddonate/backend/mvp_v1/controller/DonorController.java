package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.DonorService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/donor")
@PreAuthorize("hasRole('DONOR')")
public class DonorController {

    private final DonorService donorService;
    private final CurrentUserService currentUserService;

    public DonorController(
            DonorService donorService,
            CurrentUserService currentUserService
    ) {
        this.donorService = donorService;
        this.currentUserService = currentUserService;
    }

    // ✅ VERIFIED ONLY + DTO
    @GetMapping("/requests")
    public ResponseEntity<?> viewVerifiedRequests() {
        return ResponseEntity.ok(
                donorService.viewVerifiedRequests()
                        .stream()
                        .map(StudentRequestMapper::toDonor)
                        .toList()
        );
    }

    @PostMapping("/fund/{requestId}")
    public ResponseEntity<?> fund(
            @PathVariable Long requestId,
            @RequestBody Map<String, BigDecimal> body
    ) {
        return ResponseEntity.ok(
                donorService.fund(
                        currentUserService.getCurrentUser(),
                        requestId,
                        body.get("amount")
                )
        );
    }
}
