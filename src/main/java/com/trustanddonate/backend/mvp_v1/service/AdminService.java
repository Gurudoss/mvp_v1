package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.AdminDashboardResponse;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
    private final RequestTrackingService trackingService;
    private final AdminAuditLogRepository auditRepo;
    private final FileStorageService fileStorageService;

    public AdminService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
            RequestTrackingService trackingService,
            AdminAuditLogRepository auditRepo,
            FileStorageService fileStorageService
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
        this.auditRepo = auditRepo;
        this.fileStorageService = fileStorageService;
    }

    /**
     * 🔹 Dashboard Metrics
     * Fulfills "Admin Data -> Dashboard Metrics" requirement.
     */
    public AdminDashboardResponse getDashboardMetrics() {
        long totalStudents = requestRepo.count();
        
        long totalFunded = requestRepo.countByStatusIn(List.of(
                RequestStatus.FUNDED,
                RequestStatus.DISBURSED,
                RequestStatus.COMPLETED
        ));

        BigDecimal totalMoneyFlow = requestRepo.sumTotalFundedAmount();
        if (totalMoneyFlow == null) totalMoneyFlow = BigDecimal.ZERO;

        long pendingCases = requestRepo.countByStatus(RequestStatus.CREATED);

        return new AdminDashboardResponse(totalStudents, totalFunded, totalMoneyFlow, pendingCases);
    }

    public StudentRequest getRequestById(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    // 🔍 SEARCH (Delegates to Repo)
    public Page<StudentRequest> searchRequests(String search, RequestStatus status, LocalDate deadlineBefore, Pageable pageable) {
        return requestRepo.findForAdmin(
                (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null,
                status,
                deadlineBefore,
                pageable
        );
    }

    /**
     * 🔹 Student Management: Verification Control
     * Updates the granular verification flags and notes.
     */
    @Transactional
    public StudentRequest updateVerificationDetails(Long requestId, boolean isStudentVerified, boolean isCollegeVerified, boolean isParentVerified, String notes, String adminName) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // Mapping new generic flags to specific internal ones or keeping both
        request.setIsStudentVerified(isStudentVerified);
        request.setIdentityChecked(isStudentVerified); // Sync for legacy
        
        request.setIsCollegeVerified(isCollegeVerified);
        request.setCollegeConfirmed(isCollegeVerified); // Sync for legacy
        
        request.setIsParentVerified(isParentVerified);
        request.setVerificationNotes(notes);
        
        // Log who verified it (Basic Audit)
        request.setVerifiedBy(adminName);
        request.setVerifiedAt(LocalDateTime.now());

        // Audit
        logAudit(adminName, "UPDATE_VERIFICATION", "Request ID: " + requestId);

        return requestRepo.save(request);
    }

    /**
     * 🔹 Student Management: Approve (Verify)
     * Transitions state from CREATED -> VERIFIED. Includes mandatory tracking.
     */
    @Transactional
    public void verifyRequest(Long requestId, User admin) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        if (request.getStatus() != RequestStatus.CREATED) {
            throw new IllegalStateException("Only CREATED requests can be verified. Current status: " + request.getStatus());
        }

        request.setStatus(RequestStatus.VERIFIED);
        request.setVerifiedBy(admin.getName());
        request.setVerifiedAt(LocalDateTime.now());

        requestRepo.save(request);

        // 🔹 TRACKING (Non-negotiable)
        trackingService.track(request, RequestStatus.VERIFIED, "ADMIN", "Request verified and approved by " + admin.getName());
        logAudit(admin.getEmail(), "VERIFY_REQUEST", "Request ID: " + requestId);
    }

    /**
     * 🔹 Student Management: Reject
     */
    @Transactional
    public void rejectRequest(Long requestId, User admin, String reason) {
        StudentRequest request = requestRepo.findById(requestId).orElseThrow();
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(reason);
        
        requestRepo.save(request);

        trackingService.track(request, RequestStatus.REJECTED, "ADMIN", "Request rejected. Reason: " + reason);
        logAudit(admin.getEmail(), "REJECT_REQUEST", "Request ID: " + requestId);
    }

    // 💰 DONATION MANAGEMENT
    public Page<Donation> getUnverifiedDonations(Pageable pageable) {
        return donationRepo.findByVerifiedFalse(pageable);
    }

    @Transactional
    public void verifyDonation(Long donationId, User admin) {
        Donation donation = donationRepo.findById(donationId)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        if (donation.isVerified()) return;

        donation.setVerified(true);
        donationRepo.save(donation);

        // 🔒 CRITICAL: Lock the request row to prevent race conditions during concurrent verifications
        // This ensures that if two admins verify donations for the same request at the same time,
        // one waits for the other, preventing over-funding state corruption.
        StudentRequest req = requestRepo.findByIdForUpdate(donation.getRequest().getId())
                .orElseThrow(() -> new RuntimeException("Request not found for locking"));

        // Update Student Request Funded Amount
        req.setFundedAmount(req.getFundedAmount().add(donation.getAmount()));

        // Check if Fully Funded
        if (req.getFundedAmount().compareTo(req.getAmountRequested()) >= 0) {
            if (req.getStatus() != RequestStatus.FUNDED) {
                req.setStatus(RequestStatus.FUNDED);
                trackingService.track(req, RequestStatus.FUNDED, "SYSTEM", "Target amount reached via donation ID: " + donationId);
            }
        } else {
            trackingService.track(req, req.getStatus(), "ADMIN", "Donation of " + donation.getAmount() + " verified.");
        }
        requestRepo.save(req);
        logAudit(admin.getEmail(), "VERIFY_DONATION", "Donation ID: " + donationId);
    }

    // 💸 DISBURSEMENT
    @Transactional
    public void markTransferCompleted(Long requestId, User admin) {
        StudentRequest req = requestRepo.findById(requestId).orElseThrow();
        if (req.getStatus() != RequestStatus.FUNDED) {
            throw new IllegalStateException("Request must be FUNDED before transfer.");
        }
        req.setStatus(RequestStatus.DISBURSED);
        req.setDisbursed(true);
        req.setDisbursedAt(LocalDateTime.now());
        
        requestRepo.save(req);
        trackingService.track(req, RequestStatus.DISBURSED, "ADMIN", "Funds transferred to college.");
        logAudit(admin.getEmail(), "DISBURSE_FUNDS", "Request ID: " + requestId);
    }

    public void postPublicUpdate(Long requestId, User admin, String message) {
        StudentRequest req = requestRepo.findById(requestId).orElseThrow();
        trackingService.track(req, req.getStatus(), "ADMIN", "UPDATE: " + message);
    }

    public void uploadReceipt(Long requestId, User admin, MultipartFile file) throws Exception {
        StudentRequest req = requestRepo.findById(requestId).orElseThrow();
        String path = fileStorageService.saveFile(file);
        // Logic for admin uploading a receipt (maybe disbursement proof?)
        req.setPaymentProof(path); // Admin proof of payment TO college
        requestRepo.save(req);
    }

    public List<AdminAuditLog> getAuditLogs() {
        return auditRepo.findAll();
    }

    private void logAudit(String email, String action, String target) {
        AdminAuditLog log = new AdminAuditLog();
        log.setActorEmail(email);
        log.setAction(action);
        log.setTarget(target);
        auditRepo.save(log);
    }

    /**
     * 🔹 Fraud Detection Flags
     * Runs automated checks before an admin reviews a request.
     */
    @Transactional
    public void runFraudChecks(Long requestId) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        boolean fraudDetected = false;

        // 1. Check for Duplicate Phone Numbers
        // If other requests exist with the same private phone number, flag it.
        List<StudentRequest> duplicates = requestRepo.findByPhoneNumber(request.getPhoneNumber());
        // We check > 1 because the list includes the current request itself
        if (duplicates.size() > 1) {
            request.setDuplicatePhoneFlag(true);
            fraudDetected = true;
        } else {
            request.setDuplicatePhoneFlag(false);
        }

        // 2. Duplicate Document Flag
        // (Placeholder: Logic would typically check file hashes. Defaulting to false for now)
        request.setDuplicateDocumentFlag(false);

        // 3. Suspicious Activity Flag (Placeholder for future logic)
        // e.g., High frequency requests from same IP, or mismatched college/location
        if (fraudDetected) {
            request.setSuspiciousActivityFlag(true);
        } else {
            request.setSuspiciousActivityFlag(false);
        }

        requestRepo.save(request);
    }
}