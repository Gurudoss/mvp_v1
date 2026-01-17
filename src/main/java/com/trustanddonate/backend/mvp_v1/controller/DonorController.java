package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.DonorService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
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

    // ✅ Donor sees ONLY verified requests
    @GetMapping("/requests")
    public ResponseEntity<List<StudentRequest>> viewVerifiedRequests() {
        return ResponseEntity.ok(donorService.viewVerifiedRequests());
    }

    // 💰 Donor funds a request
    @PostMapping("/fund/{requestId}")
    public ResponseEntity<StudentRequest> fund(
            @PathVariable Long requestId,
            @RequestBody Map<String, BigDecimal> body
    ) {
        BigDecimal amount = body.get("amount");

        return ResponseEntity.ok(
                donorService.fund(
                        currentUserService.getCurrentUser(),
                        requestId,
                        amount
                )
        );
    }
}
