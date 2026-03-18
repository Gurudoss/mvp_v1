package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.RejectRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.mapper.DonationMapper;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.service.AdminService;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

    // 🔍 SEARCH REQUESTS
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

    // 📄 GET SINGLE REQUEST
    @GetMapping("/request/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(
                StudentRequestMapper.toAdmin(
                        adminService.getRequestById(id)
                )
        );
    }

    // 📊 TRACKING
    @GetMapping("/request/{id}/tracking")
    public ResponseEntity<?> adminTracking(@PathVariable Long id) {
        var req = adminService.getRequestById(id);
        return ResponseEntity.ok(trackingService.getTracking(req));
    }

    // ✅ VERIFY REQUEST
    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(@PathVariable Long id) {
        User admin = currentUserService.getCurrentUser();
        adminService.verifyRequest(id, admin);
        return ResponseEntity.ok().build();
    }

    // ❌ REJECT REQUEST
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> reject(
            @PathVariable Long id,
            @RequestBody RejectRequestDto dto
    ) {
        User admin = currentUserService.getCurrentUser();
        adminService.rejectRequest(id, admin, dto.getReason());
        return ResponseEntity.ok().build();
    }

    // 💰 UNVERIFIED DONATIONS
    @GetMapping("/donations/unverified")
    public ResponseEntity<Page<AdminDonationResponse>> getUnverifiedDonations(Pageable pageable) {
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        Page<Donation> unverifiedDonations = adminService.getUnverifiedDonations(pageable);

        return ResponseEntity.ok(
                unverifiedDonations.map(donation -> DonationMapper.toAdminDonationResponse(donation, baseUrl))
        );
    }

    // ✅ VERIFY DONATION
    @PostMapping("/donations/{donationId}/verify")
    public ResponseEntity<?> verifyDonation(@PathVariable Long donationId) {
        User admin = currentUserService.getCurrentUser();
        adminService.verifyDonation(donationId, admin);
        return ResponseEntity.ok(Map.of("message", "Donation verified successfully."));
    }

    // 💸 MARK TRANSFER COMPLETE
    @PostMapping("/request/{requestId}/transfer-complete")
    public ResponseEntity<?> markTransferCompleted(@PathVariable Long requestId) {
        User admin = currentUserService.getCurrentUser();
        adminService.markTransferCompleted(requestId, admin);
        return ResponseEntity.ok(Map.of("message", "Transfer marked as completed."));
    }

    // 📢 POST UPDATE
    @PostMapping("/request/{requestId}/update")
    public ResponseEntity<?> postPublicUpdate(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> payload
    ) {
        User admin = currentUserService.getCurrentUser();
        adminService.postPublicUpdate(requestId, admin, payload.get("message"));
        return ResponseEntity.ok(Map.of("message", "Public update posted."));
    }

    // 🧾 UPLOAD RECEIPT
    @PostMapping(value = "/request/{id}/upload-receipt", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadReceipt(
            @PathVariable Long id,
            @RequestParam("receipt") MultipartFile receipt
    ) throws Exception {

        User admin = currentUserService.getCurrentUser();
        adminService.uploadReceipt(id, admin, receipt);

        return ResponseEntity.ok(
                Map.of("message", "Receipt uploaded successfully")
        );
    }

    // 🧾 AUDIT LOGS
    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }
}