package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.DonateRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.response.ApiResponse;
import com.trustanddonate.backend.mvp_v1.exception.BusinessRuleException;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.DonorService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/donor")
public class DonorController {

    private final DonorService donorService;
    private final CurrentUserService currentUserService;
    private final RequestTrackingService trackingService;

    public DonorController(DonorService donorService, CurrentUserService currentUserService, RequestTrackingService trackingService) {
        this.donorService = donorService;
        this.currentUserService = currentUserService;
        this.trackingService = trackingService;
    }

    @GetMapping("/requests")
public ResponseEntity<?> searchRequests(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) BigDecimal minAmount,
        @RequestParam(required = false) BigDecimal maxAmount,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {
    size = Math.min(size, 50);
    if (search != null && search.trim().isEmpty()) search = null; // ✅ FIX: Handle empty search string
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return ResponseEntity.ok(ApiResponse.success(
            donorService.searchRequests(search, minAmount, maxAmount, pageable)
                    .map(StudentRequestMapper::toDonorList), // ✅ list mapper
            "Requests fetched"
    ));
}

    // ✅ GET SINGLE REQUEST — mapper must include completionMessage, completionDocs, completedBy
    @GetMapping("/request/{id}")
public ResponseEntity<?> getRequestById(
        @PathVariable Long id
) {

    var donor =
            currentUserService.getCurrentUser();

    return ResponseEntity.ok(
            ApiResponse.success(
                    StudentRequestMapper.toDonor(
                            donorService.getVerifiedRequestById(
                                    id,
                                    donor
                            )
                    ),
                    "Request fetched"
            )
    );
}

    // ✅ TRACKING
   @GetMapping("/request/{id}/tracking")
public ResponseEntity<?> donorTracking(
        @PathVariable Long id
) {

    var donor =
            currentUserService.getCurrentUser();

    var req =
            donorService.getVerifiedRequestById(
                    id,
                    donor
            );

    return ResponseEntity.ok(
            ApiResponse.success(
                    trackingService.getTracking(req),
                    "Tracking fetched"
            )
    );
}

    // ✅ UPLOAD PAYMENT PROOF
    // FIX: removed duplicate @RequestParam("requestId") — id comes from @PathVariable only
    @PostMapping(value = "/request/{requestId}/upload-proof", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadProof(
            @PathVariable Long requestId,                         // ✅ from URL
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("transactionId") String transactionId,
            @RequestParam("paymentProof") MultipartFile paymentProof
    ) throws Exception {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
    throw new IllegalArgumentException("Invalid amount");

}
if (transactionId == null || transactionId.isBlank()) {
    throw new IllegalArgumentException("Transaction ID required");
}
if (paymentProof == null || paymentProof.isEmpty()) {
    throw new IllegalArgumentException("Payment proof required");
}

        var donor = currentUserService.getCurrentUser();
        donorService.submitDonationProof(requestId, amount, transactionId, paymentProof, donor);
        return ResponseEntity.ok(ApiResponse.success(null, "Payment proof submitted"));
    }

    //  MY DONATIONS HISTORY
    @GetMapping("/my-donations")
    public ResponseEntity<?> myDonations() {
        var donor = currentUserService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                donorService.getDonorImpactData(donor).getDonationHistory(),
                "History fetched"
        ));
    }

    // ✅ FUND REQUEST (direct, with idempotency)
    @PostMapping("/fund/{requestId}")
    public ResponseEntity<?> fund(
            @PathVariable Long requestId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody DonateRequestDto dto
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessRuleException("Idempotency-Key header is required");
        }
        donorService.fund(currentUserService.getCurrentUser(), requestId, dto.amount, idempotencyKey);
        return ResponseEntity.ok(ApiResponse.success(null, "Funded successfully"));
    }
    @GetMapping("/stats")
public ResponseEntity<?> getStats() {

    var donor = currentUserService.getCurrentUser();

    return ResponseEntity.ok(
            ApiResponse.success(
                    donorService.getDonorImpactData(donor),
                    "Stats fetched"
            )
    );
}

}