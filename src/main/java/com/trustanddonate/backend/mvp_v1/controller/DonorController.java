package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.DonorService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;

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
    private final RequestTrackingService trackingService;

    public DonorController(
            DonorService donorService,
            CurrentUserService currentUserService,
            RequestTrackingService trackingService
    ) {
        this.donorService = donorService;
        this.currentUserService = currentUserService;
        this.trackingService = trackingService;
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
    @GetMapping("/request/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(
                StudentRequestMapper.toDonor(
                        donorService.getVerifiedRequestById(id)
                        )
                        );
                }

    @GetMapping("/request/{id}/tracking")
@PreAuthorize("hasRole('DONOR')")
public ResponseEntity<?> donorTracking(@PathVariable Long id) {
    var req = donorService.getVerifiedRequestById(id);
    return ResponseEntity.ok(trackingService.getTracking(req));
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
