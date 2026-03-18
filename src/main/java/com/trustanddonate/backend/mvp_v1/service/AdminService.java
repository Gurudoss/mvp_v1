package com.trustanddonate.backend.mvp_v1.service;


import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
    private final RequestTrackingService trackingService;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    public AdminService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
            RequestTrackingService trackingService,
            FileStorageService fileStorageService,
            UserRepository userRepo,
            AuditLogService auditLogService
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
        this.fileStorageService = fileStorageService;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
    }

    //
    @Transactional(readOnly = true)
    public Page<StudentRequest> searchRequests(
            String search,
            RequestStatus status,
            LocalDate deadlineBefore,
            Pageable pageable
    ) {
        String searchPattern = (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null;

        return requestRepo.findForAdmin(
                searchPattern,
                status,
                deadlineBefore,
                pageable
        );
    }


    @Transactional(readOnly = true)
    public StudentRequest getRequestById(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Request with ID " + id + " not found"));
    }

    // ✅ VERIFY REQUEST
    public StudentRequest verifyRequest(Long requestId, User admin) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        // 🔒 State machine validation
        RequestStateGuard.ensureCanVerify(request.getStatus());

        request.setStatus(RequestStatus.VERIFIED);
        request.setVerifiedBy(admin.getEmail());
        request.setVerifiedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(request);

        trackingService.track(
                saved,
                RequestStatus.VERIFIED,
                "ADMIN",
                "Request verified by admin"
        );

        return saved;
    }

    // ❌ REJECT REQUEST
    public void rejectRequest(Long requestId, User admin, String reason) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        // 🔒 State machine validation
        RequestStateGuard.ensureCanReject(request.getStatus());

        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(reason);

        StudentRequest saved = requestRepo.save(request);

        trackingService.track(
                saved,
                RequestStatus.REJECTED,
                "ADMIN",
                "Request rejected: " + reason
        );
    }

    public Page<Donation> getUnverifiedDonations(Pageable pageable) {
        return donationRepo.findByVerified(false, pageable);
    }

    // VERIFY DONATION
    @Transactional
    public void verifyDonation(Long donationId, User admin) {

        Donation donation = donationRepo.findById(donationId)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        donation.setVerified(true);

        StudentRequest req = donation.getRequest();

        BigDecimal newTotal =
                req.getFundedAmount().add(donation.getAmount());

        req.setFundedAmount(newTotal);

        if (newTotal.compareTo(req.getAmountRequested()) >= 0) {

            req.setStatus(RequestStatus.FUNDED);

            trackingService.track(
                    req,
                    RequestStatus.FUNDED,
                    "SYSTEM",
                    "Request fully funded"
            );
        }

        donationRepo.save(donation);
        requestRepo.save(req);
    }

    // MARK DISBURSED
    @Transactional
    public StudentRequest markTransferCompleted(Long requestId, User admin) {

        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        // 🔒 State machine validation
        if (request.getStatus() != RequestStatus.FUNDED) {
            throw new IllegalStateException("Request must be fully funded before disbursing.");
        }

        request.setStatus(RequestStatus.DISBURSED);
        request.setDisbursed(true);
        request.setDisbursedAt(LocalDateTime.now());
        StudentRequest saved = requestRepo.save(request);

        trackingService.track(
                saved,
                RequestStatus.DISBURSED,
                "ADMIN",
                "Funds transferred to institution"
        );

        return saved;
    }

    public void postPublicUpdate(Long requestId, User admin, String message) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        trackingService.track(
                req,
                req.getStatus(), // Use the current status
                "ADMIN",
                message
        );
    }

    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }

    // ADMIN UPLOAD RECEIPT
    @Transactional
    public StudentRequest uploadReceipt(
            Long requestId,
            User admin,
            MultipartFile receipt
    ) throws Exception {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        String path = fileStorageService.saveFile(receipt);

        req.setFeeReceiptPath(path);
        req.setReceiptUploadedBy("ADMIN");
        req.setStatus(RequestStatus.COMPLETED);
        req.setCompletedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);

        trackingService.track(
                saved,
                RequestStatus.COMPLETED,
                "ADMIN",
                "Admin uploaded college fee receipt"
        );

        return saved;
    }
}