package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.RejectRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
<<<<<<< HEAD
import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.User;
=======
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
import com.trustanddonate.backend.mvp_v1.service.AdminService;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;

<<<<<<< HEAD
import java.util.List;
import java.util.Map;
=======
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final RequestTrackingService trackingService;
    private final CurrentUserService currentUserService;

    public AdminController(
            AdminService adminService,
            RequestTrackingService trackingService,
            CurrentUserService currentUserService
    ) {
        this.adminService = adminService;
        this.trackingService = trackingService;
        this.currentUserService = currentUserService;
    }

<<<<<<< HEAD
    // ALL REQUESTS
=======
    // 🔍 ADMIN SEARCH (DAY 30)
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    @GetMapping("/requests")
    public ResponseEntity<?> searchRequests(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) LocalDate deadlineBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        size = Math.min(size, 50);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        return ResponseEntity.ok(
                adminService
                        .searchRequests(search, status, deadlineBefore, pageable)
                        .map(StudentRequestMapper::toAdmin)
        );
    }

<<<<<<< HEAD
    // SINGLE REQUEST
    @GetMapping("/request/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
=======
    // ✅ VERIFY
    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(
            @PathVariable Long id,
            Authentication authentication
    ) {
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        return ResponseEntity.ok(
                StudentRequestMapper.toAdmin(
                        adminService.getRequestById(id)
                )
        );
    }

<<<<<<< HEAD
    // TRACKING
    @GetMapping("/request/{id}/tracking")
    public ResponseEntity<?> adminTracking(@PathVariable Long id) {
        var req = adminService.getRequestById(id);
        return ResponseEntity.ok(trackingService.getTracking(req));
    }

    // VERIFY
    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(@PathVariable Long id) {
        User admin = currentUserService.getCurrentUser();
        adminService.verifyRequest(id, admin);
        return ResponseEntity.ok().build();
    }

    // REJECT (WITH REASON)
=======
    // ❌ REJECT
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> reject(
            @PathVariable Long id,
            @RequestBody RejectRequestDto dto
    ) {
        User admin = currentUserService.getCurrentUser();
        adminService.rejectRequest(id, admin, dto.getReason());
        return ResponseEntity.ok().build();
    }

<<<<<<< HEAD
    // STEP 6: Get unverified donations
    @GetMapping("/donations/unverified")
    public ResponseEntity<List<Donation>> getUnverifiedDonations() {
        return ResponseEntity.ok(adminService.getUnverifiedDonations());
    }

    // STEP 4 & 6: Verify a donation
    @PostMapping("/donations/{donationId}/verify")
    public ResponseEntity<?> verifyDonation(@PathVariable Long donationId) {
        User admin = currentUserService.getCurrentUser();
        adminService.verifyDonation(donationId, admin);
        return ResponseEntity.ok(Map.of("message", "Donation verified successfully."));
    }

    // STEP 6: Mark transfer as completed
    @PostMapping("/request/{requestId}/transfer-complete")
    public ResponseEntity<?> markTransferCompleted(@PathVariable Long requestId) {
        User admin = currentUserService.getCurrentUser();
        adminService.markTransferCompleted(requestId, admin);
        return ResponseEntity.ok(Map.of("message", "Transfer marked as completed."));
    }

    // STEP 6: Post a public update
    @PostMapping("/request/{requestId}/update")
    public ResponseEntity<?> postPublicUpdate(@PathVariable Long requestId, @RequestBody Map<String, String> payload) {
        User admin = currentUserService.getCurrentUser();
        adminService.postPublicUpdate(requestId, admin, payload.get("message"));
        return ResponseEntity.ok(Map.of("message", "Public update posted."));
    }
    @PostMapping(value="/request/{id}/upload-receipt", consumes="multipart/form-data")
    public ResponseEntity<?> uploadReceipt(
        @PathVariable Long id,
        @RequestParam("receipt") MultipartFile receipt
        ) throws Exception {
            User admin = currentUserService.getCurrentUser();
            adminService.uploadReceipt(id, admin, receipt);
            return ResponseEntity.ok(
                Map.of("message","Receipt uploaded successfully")
            );
        }
=======
    // 🧾 AUDIT LOGS
    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    }
