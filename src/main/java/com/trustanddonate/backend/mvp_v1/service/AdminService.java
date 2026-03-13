package com.trustanddonate.backend.mvp_v1.service;

<<<<<<< HEAD
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
=======
import com.trustanddonate.backend.mvp_v1.model.AdminAuditLog;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
    private final RequestTrackingService trackingService;
    private final FileStorageService fileStorageService;

    public AdminService(
            StudentRequestRepository requestRepo,
<<<<<<< HEAD
            DonationRepository donationRepo,
            RequestTrackingService trackingService,
            FileStorageService fileStorageService
=======
            UserRepository userRepo,
            AuditLogService auditLogService
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
        this.fileStorageService = fileStorageService;
    }

    // ================= DAY 30: SEARCH + FILTER + PAGINATION =================
    public Page<StudentRequest> searchRequests(
            String search,
            RequestStatus status,
            LocalDate deadlineBefore,
            Pageable pageable
    ) {
        return requestRepo.findForAdmin(
                search,
                status,
                deadlineBefore,
                pageable
        );
    }
<<<<<<< HEAD

    public StudentRequest getRequestById(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    // VERIFY REQUEST
    public StudentRequest verifyRequest(Long requestId, User admin) {
=======

    // ================= VERIFY REQUEST =================
    public StudentRequest verifyRequest(Long requestId, String adminEmail) {

        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

<<<<<<< HEAD
        req.setStatus(RequestStatus.VERIFIED);
        req.setVerifiedBy(admin.getEmail());
        req.setVerifiedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);
=======
        // 🔒 State machine validation
        RequestStateGuard.ensureCanVerify(request.getStatus());

        request.setStatus(RequestStatus.VERIFIED);
        StudentRequest saved = requestRepo.save(request);
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

        trackingService.track(
                saved,
                RequestStatus.VERIFIED,
                "ADMIN",
                "Request verified by admin"
        );

        return saved;
    }
<<<<<<< HEAD
=======

    // ================= REJECT REQUEST =================
    public StudentRequest rejectRequest(Long requestId, String adminEmail) {
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

    // REJECT REQUEST
    public void rejectRequest(Long requestId, User admin, String reason) {

        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

<<<<<<< HEAD
        req.setStatus(RequestStatus.REJECTED);
        req.setRejectionReason(reason);

        requestRepo.save(req);

        trackingService.track(
                req,
                RequestStatus.REJECTED,
                "ADMIN",
                "Request rejected: " + reason
        );
    }

    public List<Donation> getUnverifiedDonations() {
        return donationRepo.findByVerified(false);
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

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.FUNDED) {
            throw new RuntimeException("Request must be fully funded");
        }

        req.setStatus(RequestStatus.DISBURSED);
        req.setDisbursed(true);
        req.setDisbursedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);
=======
        // 🔒 State machine validation
        RequestStateGuard.ensureCanReject(request.getStatus());

        request.setStatus(RequestStatus.REJECTED);
        StudentRequest saved = requestRepo.save(request);
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

        trackingService.track(
                saved,
                RequestStatus.DISBURSED,
                "ADMIN",
                "Funds transferred to institution"
        );

        return saved;
    }

<<<<<<< HEAD
    public void postPublicUpdate(Long requestId, User admin, String message) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        trackingService.track(
                req,
                req.getStatus(), // Use the current status
                "ADMIN",
                message
        );
=======
    // ================= AUDIT LOGS =================
    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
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