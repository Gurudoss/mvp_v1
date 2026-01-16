package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.DonorService;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/donor")
@PreAuthorize("hasRole('DONOR')")
public class DonorController {

    private final StudentRequestRepository requestRepo;
    private final DonorService donorService;
    private final CurrentUserService currentUserService;

    public DonorController(
            StudentRequestRepository requestRepo,
            DonorService donorService,
            CurrentUserService currentUserService
    ) {
        this.requestRepo = requestRepo;
        this.donorService = donorService;
        this.currentUserService = currentUserService;
    }

    // ✅ Donor can see VERIFIED requests only
    @GetMapping("/requests")
    public List<StudentRequest> viewVerifiedRequests() {
        return requestRepo.findByStatus(RequestStatus.VERIFIED);
    }

    // 💰 Donor funds a request
    @PostMapping("/fund/{requestId}")
    public ResponseEntity<?> fund(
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
