package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.DonorService;
<<<<<<< HEAD
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;

=======
import com.trustanddonate.backend.mvp_v1.dto.DonateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.IdempotencyKey;
import com.trustanddonate.backend.mvp_v1.exception.BusinessRuleException;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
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

<<<<<<< HEAD
    // VERIFIED ONLY + DTO
=======
    // 🔍 DONOR SEARCH (amount + purpose)
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    @GetMapping("/requests")
    public ResponseEntity<?> searchRequests(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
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
                donorService
                        .searchRequests(search, minAmount, maxAmount, pageable)
                        .map(StudentRequestMapper::toDonor)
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




    // 💰 FUND REQUEST
    @PostMapping("/fund/{requestId}")
    public ResponseEntity<?> fund(
            @PathVariable Long requestId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody DonateRequestDto dto
    ) {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
        throw new BusinessRuleException("Idempotency-Key header is required");
    }
        return ResponseEntity.ok(
                StudentRequestMapper.toDonor(
                        donorService.fund(
                                currentUserService.getCurrentUser(),
                                requestId,
                                dto.amount,
                                idempotencyKey
                        )
                )
        );
    }
}
