package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.mapper.DonationMapper;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.dto.response.RequestDocumentResponse;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;
    private final StudentRequestRepository requestRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;
    private final RequestTrackingService trackingService;
    private final RequestDocumentRepository documentRepo;
    private final DonationRepository donationRepo;

    public AdminService(
            StudentRequestRepository requestRepo,
            UserRepository userRepo,
            AuditLogService auditLogService,
            RequestTrackingService trackingService,
            RequestDocumentRepository documentRepo,
            DonationRepository donationRepo
    ) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
        this.trackingService = trackingService;
        this.documentRepo = documentRepo;
        this.donationRepo = donationRepo;
    }

    public List<StudentRequest> getAllRequests() {
        return requestRepo.findAll();
    }

    public StudentRequest getRequestById(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    public List<RequestDocumentResponse> getRequestDocuments(Long requestId) {
        var docs = documentRepo.findByRequestId(requestId);

        return docs.stream()
                .map(d -> new RequestDocumentResponse(
                        d.getId(),
                        d.getFileName(),
                        baseUrl + "/files/" + d.getFilePath()
                ))
                .toList();
    }

    public StudentRequest verifyRequest(Long requestId, User admin) {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        RequestStateGuard.ensureCanVerify(req.getStatus());

        if (documentRepo.findByRequestId(req.getId()).isEmpty()) {
            throw new RuntimeException("Cannot verify request without documents");
        }

        req.setStatus(RequestStatus.VERIFIED);
        req.setVerifiedBy(admin.getEmail());  // FIXED: Use getEmail() to get String
        req.setVerifiedAt(LocalDateTime.now());

        // STEP 2: Set all verification badges to true upon admin verification
        req.setCollegeConfirmed(true);
        req.setFeeDemandLetterVerified(true);
        req.setIdentityChecked(true);
        req.setGuardianContacted(true);

        StudentRequest saved = requestRepo.save(req);

        // Log with email string
        auditLogService.log(admin.getEmail(), "VERIFY_REQUEST", "Request ID: " + requestId);

        trackingService.track(saved, RequestStatus.VERIFIED, "ADMIN", "Request verified by admin");

        return saved;
    }

    public void rejectRequest(Long requestId, User admin, String reason) {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        RequestStateGuard.ensureCanVerify(req.getStatus());

        req.setStatus(RequestStatus.REJECTED);
        req.setRejectionReason(reason);
        req.setVerifiedBy(admin.getEmail());  // FIXED: Use getEmail() to get String
        req.setVerifiedAt(LocalDateTime.now());

        requestRepo.save(req);

        // Log with email string
        auditLogService.log(admin.getEmail(), "REJECT_REQUEST", "Request ID: " + requestId);

        trackingService.track(req, RequestStatus.REJECTED, "ADMIN", "Request rejected: " + reason);
    }

    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }

    // STEP 6: Admin Dashboard Upgrade
    public List<AdminDonationResponse> getUnverifiedDonations() {
        return donationRepo.findByVerified(false).stream()
                .map(donation -> DonationMapper.toAdminDonationResponse(donation, baseUrl))
                .toList();
    }

    // STEP 4 & 6: Admin confirms a donation payment
    @Transactional
    public void verifyDonation(Long donationId, User admin) {
        Donation donation = donationRepo.findById(donationId)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        if (donation.isVerified()) {
            throw new IllegalStateException("Donation already verified");
        }

        donation.setVerified(true);

        StudentRequest req = donation.getRequest();

        // Update funded amount
        BigDecimal newTotal = req.getFundedAmount().add(donation.getAmount());

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            // Prevent over-funding. The admin should be notified to handle this case manually.
            throw new IllegalStateException("Operation failed: Verifying this donation would exceed the requested amount. Requested: " + req.getAmountRequested() + ", Current+New: " + newTotal);
        }

        req.setFundedAmount(newTotal);

        // Check if fully funded
        if (newTotal.compareTo(req.getAmountRequested()) >= 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        donationRepo.save(donation);
        StudentRequest savedReq = requestRepo.save(req);

        // STEP 4: Donor Confirmation & Transparency
        trackingService.track(savedReq, savedReq.getStatus(), "ADMIN", "Payment received: ₹" + donation.getAmount() + " (Verified by " + admin.getEmail() + ")");

        if (savedReq.getStatus() == RequestStatus.FUNDED) {
            trackingService.track(savedReq, RequestStatus.FUNDED, "SYSTEM", "Request fully funded!");
        }
    }

    // STEP 6: Admin marks funds as transferred to the student
    @Transactional
    public StudentRequest markTransferCompleted(Long requestId, User admin) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // Assuming a guard method exists: RequestStateGuard.ensureCanDisburse(req.getStatus());
        if (req.getStatus() != RequestStatus.FUNDED) {
            throw new IllegalStateException("Request must be fully funded before disbursing.");
        }

        req.setStatus(RequestStatus.DISBURSED);
        req.setDisbursed(true);
        req.setDisbursedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);

        // STEP 4: Donor Confirmation & Transparency
        trackingService.track(saved, RequestStatus.DISBURSED, "ADMIN", "Funds transferred to student.");

        return saved;
    }

    // STEP 6: Admin posts a public update to the request timeline
    public void postPublicUpdate(Long requestId, User admin, String message) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        trackingService.track(
                req,
                req.getStatus(),
                "ADMIN",
                message
        );
    }
}
