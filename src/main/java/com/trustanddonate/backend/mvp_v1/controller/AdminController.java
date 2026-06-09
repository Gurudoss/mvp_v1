package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.RejectRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.response.ApiResponse;
import com.trustanddonate.backend.mvp_v1.mapper.DonationMapper;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.service.AdminService;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;
import com.trustanddonate.backend.mvp_v1.dto.request.RejectDonationRequest;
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
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final RequestTrackingService trackingService;
    private final CurrentUserService currentUserService;

    public AdminController(AdminService adminService, RequestTrackingService trackingService, CurrentUserService currentUserService) {
        this.adminService = adminService;
        this.trackingService = trackingService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/requests")
public ResponseEntity<?> searchRequests(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) RequestStatus status,
        @RequestParam(required = false) LocalDate deadlineBefore,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {
    size = Math.min(size, 50);
    if (search != null && search.trim().isEmpty()) search = null; // ✅ FIX: Handle empty search string
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return ResponseEntity.ok(ApiResponse.success(
            adminService.searchRequests(search, status, deadlineBefore, pageable)
                    .map(StudentRequestMapper::toAdminList), // ✅ list mapper
            "Requests fetched"
    ));
}

    // ✅ GET SINGLE REQUEST — mapper returns parentPhone, pendingPayments, documents, completionDocs
    @GetMapping("/request/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                adminService.getRequestById(id),
                "Request fetched"
        ));
    }

    // ✅ TRACKING
    @GetMapping("/request/{id}/tracking")
    public ResponseEntity<?> adminTracking(@PathVariable Long id) {
        var req = adminService.findRequestById(id);
        return ResponseEntity.ok(ApiResponse.success(trackingService.getTracking(req), "Tracking fetched"));
    }

    // ✅ VERIFY REQUEST
    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(@PathVariable Long id) {
        User admin = currentUserService.getCurrentUser();
        adminService.verifyRequest(id, admin);
        return ResponseEntity.ok(ApiResponse.success(null, "Request verified"));
    }

    // ✅ REJECT REQUEST — body: { reason }
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> reject(@PathVariable Long id, @RequestBody RejectRequestDto dto) {
        User admin = currentUserService.getCurrentUser();
        
        if (dto.getReason() == null || dto.getReason().isBlank()) {
    throw new IllegalArgumentException("Reject reason is required");
        }

    adminService.rejectRequest(id, admin, dto.getReason());
        return ResponseEntity.ok(ApiResponse.success(null, "Request rejected"));
    }

    // ✅ GET UNVERIFIED DONATIONS LIST
    @GetMapping("/donations/unverified")
public ResponseEntity<?> getUnverifiedDonations(Pageable pageable) {
    pageable = PageRequest.of(
    pageable.getPageNumber(),
    Math.min(pageable.getPageSize(), 50),
    Sort.by("createdAt").descending()
);
    return ResponseEntity.ok(ApiResponse.success(
            adminService.getUnverifiedDonations(pageable),
            "Fetched"
    ));
}

    // ✅ VERIFY DONATION — frontend calls adminApi.verifyDonation(donationId)
    @PostMapping("/donations/{donationId}/verify")
    public ResponseEntity<?> verifyDonation(@PathVariable Long donationId) {
        User admin = currentUserService.getCurrentUser();
        adminService.verifyDonation(donationId, admin);
        return ResponseEntity.ok(ApiResponse.success(null, "Donation verified"));
    }

    // ✅ CONFIRM PAYMENT — marks request as PAYMENT_CONFIRMED
    @PostMapping("/request/{requestId}/payment-confirm")
    public ResponseEntity<?> confirmPayment(@PathVariable Long requestId) {
        User admin = currentUserService.getCurrentUser();
        adminService.confirmPayment(requestId, admin);
        return ResponseEntity.ok(ApiResponse.success(null, "Payment confirmed"));
    }

   @PostMapping("/donations/{id}/reject")
public ResponseEntity<?> rejectDonation(
        @PathVariable Long id,
        @RequestBody RejectDonationRequest request
) {

    adminService.rejectDonation(
        id,
        request.getReason()
    );

    return ResponseEntity.ok(
        ApiResponse.success(
            null,
            "Donation rejected"
        )
    );
}
    
    @PostMapping(
    "/requests/{id}/payment-confirmation"
)
public ResponseEntity<?> savePaymentConfirmation(

        @PathVariable Long id,

        @RequestParam("message")
        String message,

        @RequestParam("file")
        MultipartFile file

) throws Exception {

    adminService.savePaymentConfirmation(
            id,
            message,
            file
    );

    return ResponseEntity.ok(
            ApiResponse.success(
                    null,
                    "Payment confirmation saved"
            )
    );
}

    // ✅ POST PUBLIC UPDATE
    @PostMapping("/request/{requestId}/update")
    public ResponseEntity<?> postPublicUpdate(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> payload
    ) {
        User admin = currentUserService.getCurrentUser();
        adminService.postPublicUpdate(requestId, admin, payload.get("message"));
        return ResponseEntity.ok(ApiResponse.success(null, "Public update posted"));
    }

    //  ADMIN BACKUP COMPLETION UPLOAD
    // Frontend: adminApi.uploadCompletion(id, file, note) → POST /admin/request/{id}/complete
    @PostMapping(value = "/request/{id}/complete", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadCompletion(
            @PathVariable Long id,
            @RequestParam("completionDocs") MultipartFile completionDocs,
            @RequestParam(value = "completionMessage", required = false) String completionMessage
    ) throws Exception {
        User admin = currentUserService.getCurrentUser();
        if (completionDocs == null || completionDocs.isEmpty()) {
    throw new IllegalArgumentException("Completion document required");
        }
    adminService.completeRequestByAdmin(id, admin, completionDocs, completionMessage);
        return ResponseEntity.ok(ApiResponse.success(null, "Completion uploaded"));
    }

    // ✅ AUDIT LOGS
    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAuditLogs(), "Logs fetched"));
    }
}