package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.AdminDashboardResponse;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.mapper.DonationMapper;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminRequestResponse;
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
    private final RequestDocumentRepository docRepo;
    private final StudentProfileRepository profileRepo;

    public AdminService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
            RequestTrackingService trackingService,
            AdminAuditLogRepository auditRepo,
            FileStorageService fileStorageService,
            RequestDocumentRepository docRepo,
            StudentProfileRepository profileRepo
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
        this.auditRepo = auditRepo;
        this.fileStorageService = fileStorageService;
        this.docRepo = docRepo;
        this.profileRepo = profileRepo;
    }

    // ✅ DASHBOARD METRICS
    public AdminDashboardResponse getDashboardMetrics() {
        long totalStudents = requestRepo.count();
        long totalFunded = requestRepo.countByStatusIn(List.of(
                RequestStatus.FUNDED,
                RequestStatus.PAYMENT_SUBMITTED,
                RequestStatus.PAYMENT_CONFIRMED,
                RequestStatus.COMPLETED
        ));
        BigDecimal totalMoneyFlow = requestRepo.sumTotalFundedAmount();
        if (totalMoneyFlow == null) totalMoneyFlow = BigDecimal.ZERO;
        long pendingCases = requestRepo.countByStatus(RequestStatus.CREATED);

        return new AdminDashboardResponse(totalStudents, totalFunded, totalMoneyFlow, pendingCases);
    }

    // ✅ GET SINGLE REQUEST (DTO for Frontend)
    @Transactional(readOnly = true)
    public AdminRequestResponse getRequestById(Long id) {
        return StudentRequestMapper.toAdmin(findRequestById(id));
    }

    // ✅ GET SINGLE REQUEST (Entity for Internal Logic)
    @Transactional(readOnly = true)
    public StudentRequest findRequestById(Long id) {
        return requestRepo.findByIdWithAllAssociations(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    // ✅ SEARCH REQUESTS
    public Page<StudentRequest> searchRequests(
            String search, RequestStatus status, LocalDate deadlineBefore, Pageable pageable) {
        return requestRepo.findForAdmin(
                (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null,
                status,
                deadlineBefore,
                pageable
        );
    }


    // ✅ VERIFY REQUEST → CREATED → VERIFIED
    @Transactional
    public void verifyRequest(Long requestId, User admin) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (request.getStatus() != RequestStatus.READY_FOR_REVIEW) {
    throw new IllegalStateException("Only READY_FOR_REVIEW requests can be verified.");
}

        request.setStatus(RequestStatus.VERIFIED);
        request.setVerifiedBy(admin.getName());
        request.setVerifiedAt(LocalDateTime.now());
        requestRepo.save(request);

        trackingService.track(request, RequestStatus.VERIFIED, "ADMIN", "Verified by admin: " + admin.getName());
        logAudit(admin.getEmail(), "VERIFY_REQUEST", "Request ID: " + requestId);
    }

    // ✅ REJECT REQUEST
    @Transactional
    public void rejectRequest(Long requestId, User admin, String reason) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        if (request.getStatus() == RequestStatus.COMPLETED) {
    throw new IllegalStateException("Cannot reject completed request");
}

        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(reason);
        requestRepo.save(request);
        

        trackingService.track(request, RequestStatus.REJECTED, "ADMIN", "Rejected. Reason: " + reason);
        logAudit(admin.getEmail(), "REJECT_REQUEST", "Request ID: " + requestId);
    }

    // ✅ GET UNVERIFIED DONATIONS
    // ✅ GET UNVERIFIED DONATIONS (FINAL FIXED)
public Page<AdminDonationResponse> getUnverifiedDonations(Pageable pageable) {

    String baseUrl = org.springframework.web.servlet.support.ServletUriComponentsBuilder
            .fromCurrentContextPath()
            .build()
            .toUriString();

    return donationRepo.findUnverifiedWithRequest(pageable)
            .map(d -> DonationMapper.toAdminDonationResponse(d, baseUrl));
}

    // ✅ VERIFY DONATION → updates fundedAmount, may set FUNDED
    @Transactional
public void verifyDonation(Long donationId, User admin) {

    Donation donation = donationRepo.findById(donationId)
            .orElseThrow(() -> new RuntimeException("Donation not found"));

    if (donation.isVerified()) return;

    // 🔒 Lock request (prevents race condition)
    StudentRequest req = requestRepo.findByIdForUpdate(donation.getRequest().getId())
            .orElseThrow(() -> new RuntimeException("Request not found"));

    // ❌ STEP 3: BLOCK if already funded
    if (req.getFundedAmount().compareTo(req.getAmountRequested()) >= 0) {
        throw new RuntimeException("Request already fully funded");
    }

    BigDecimal remaining = req.getAmountRequested()
            .subtract(req.getFundedAmount());

    BigDecimal donationAmount = donation.getAmount();

    // 🔥 STEP 1: LIMIT DONATION (NO OVERFUND)
    if (donationAmount.compareTo(remaining) > 0) {
        donationAmount = remaining;

        // Optional: track partial acceptance
        donation.setAmount(donationAmount);
        donation.setNote("Partially accepted (extra ignored)");
    }

    // ✅ update funded amount safely
    req.setFundedAmount(
            req.getFundedAmount().add(donationAmount)
    );

    // ✅ mark donation verified
    donation.setVerified(true);
    donationRepo.save(donation);

    // 🔒 STEP 2: LOCK REQUEST WHEN FULL
    if (req.getFundedAmount().compareTo(req.getAmountRequested()) >= 0) {
        req.setStatus(RequestStatus.FUNDED);

        trackingService.track(req, RequestStatus.FUNDED,
                "SYSTEM", "Fully funded!");
    } else {
        trackingService.track(req, req.getStatus(),
                "ADMIN", "Donation of ₹" + donationAmount + " verified.");
    }

    requestRepo.save(req);

    logAudit(admin.getEmail(), "VERIFY_DONATION", "Donation ID: " + donationId);
}
    // ✅ CONFIRM PAYMENT → FUNDED/PAYMENT_SUBMITTED → PAYMENT_CONFIRMED
    @Transactional
    public void confirmPayment(Long requestId, User admin) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.FUNDED && req.getStatus() != RequestStatus.PAYMENT_SUBMITTED) {
            throw new IllegalStateException("Cannot confirm payment before request is FUNDED.");
        }

        req.setStatus(RequestStatus.PAYMENT_CONFIRMED);
        req.setPaymentConfirmedAt(LocalDateTime.now());
        requestRepo.save(req);

        trackingService.track(req, RequestStatus.PAYMENT_CONFIRMED, "ADMIN", "Payment confirmed by admin");
        logAudit(admin.getEmail(), "CONFIRM_PAYMENT", "Request ID: " + requestId);
    }

    @Transactional
public void rejectDonation(
        Long donationId,
        String reason
) {

    Donation donation =
            donationRepo.findById(donationId)
            .orElseThrow(() ->
                new RuntimeException("Donation not found"));

    donation.setPaymentRejected(true);
    donation.setVerified(false);
    donation.setPaymentRejectionReason(reason);

    donationRepo.save(donation);
}

    @Transactional
public void savePaymentConfirmation(

        Long requestId,
        String message,
        MultipartFile file

) throws Exception {

    StudentRequest req =
            requestRepo.findById(requestId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Request not found"
                            )
                    );

    // ✅ VALIDATION
    if (file == null || file.isEmpty()) {
        throw new IllegalArgumentException(
                "Confirmation proof required"
        );
    }

    // ✅ SAVE FILE
    String savedFile =
            fileStorageService.saveFile(file);

    // ✅ SAVE MESSAGE
    req.setPaymentConfirmationMessage(
            message
    );

    // ✅ SAVE FILE PATH
    req.setPaymentConfirmationFile(
            savedFile
    );
    req.setStatus(RequestStatus.PAYMENT_CONFIRMED);

    // ✅ TRACKING
    trackingService.track(
            req,
            RequestStatus.PAYMENT_CONFIRMED,
            "ADMIN",
            "Payment confirmation uploaded"
    );

    // ✅ SAVE REQUEST
    requestRepo.save(req);
}

    // ✅ POST PUBLIC UPDATE
    public void postPublicUpdate(Long requestId, User admin, String message) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        trackingService.track(req, req.getStatus(), "ADMIN", "UPDATE: " + message);
    }

    // ✅ ADMIN BACKUP COMPLETION UPLOAD
    // FIX: setCompletionMessage() — was setCompletionThankYouMessage() — mapper reads completionMessage
    @Transactional
    public void completeRequestByAdmin(
            Long requestId, User admin, MultipartFile completionDocs, String completionMessage
    ) throws Exception {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.PAYMENT_CONFIRMED && req.getStatus() != RequestStatus.FUNDED) {
            throw new IllegalStateException("Request must be FUNDED or PAYMENT_CONFIRMED before manual completion.");
        }

        String path = fileStorageService.saveFile(completionDocs);

        RequestDocument doc = new RequestDocument();
        doc.setRequest(req);
        doc.setDocType(RequestDocumentType.COMPLETION_PROOF);
        doc.setFileName("ADMIN UPLOAD: " + completionDocs.getOriginalFilename());
        doc.setFileType(completionDocs.getContentType());
        doc.setFilePath(path);
        docRepo.save(doc);

        // ✅ FIX: consistent field name — mapper reads getCompletionMessage()
        req.setCompletionMessage(completionMessage != null ? completionMessage : "Completed by Admin");
        req.setCompletedBy("ADMIN");
        req.setStatus(RequestStatus.COMPLETED);
        req.setCompletedAt(LocalDateTime.now());
        requestRepo.save(req);

        trackingService.track(req, RequestStatus.COMPLETED, "ADMIN", "Manually completed by admin");
        logAudit(admin.getEmail(), "COMPLETE_REQUEST", "Request ID: " + requestId);
    }

    // ✅ AUDIT LOGS
    public List<AdminAuditLog> getAuditLogs() {
        return auditRepo.findAll();
    }

    // ✅ FRAUD CHECKS
    @Transactional
    public void runFraudChecks(Long requestId) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        StudentProfile profile = profileRepo.findByUserId(request.getStudent().getId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        List<StudentRequest> duplicates = requestRepo.findByStudentProfilePhoneNumber(profile.getPhoneNumber());
        request.setDuplicatePhoneFlag(duplicates.size() > 1);
        request.setDuplicateDocumentFlag(false);
        request.setSuspiciousActivityFlag(duplicates.size() > 1);

        requestRepo.save(request);
    }

    // ✅ UPDATE VERIFICATION FLAGS
    @Transactional
    public StudentRequest updateVerificationDetails(
            Long requestId, boolean isStudentVerified, boolean isCollegeVerified,
            boolean isParentVerified, String notes, String adminName
    ) {
        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setIsStudentVerified(isStudentVerified);
        request.setIdentityChecked(isStudentVerified);
        request.setIsCollegeVerified(isCollegeVerified);
        request.setCollegeConfirmed(isCollegeVerified);
        request.setIsParentVerified(isParentVerified);
        request.setVerificationNotes(notes);
        request.setVerifiedBy(adminName);
        request.setVerifiedAt(LocalDateTime.now());

        trackingService.track(request, request.getStatus(), "ADMIN", "Verification details updated: " + notes);
        logAudit(adminName, "UPDATE_VERIFICATION", "Request ID: " + requestId);

        return requestRepo.save(request);
    }

    private void logAudit(String email, String action, String target) {
        AdminAuditLog log = new AdminAuditLog();
        log.setActorEmail(email);
        log.setAction(action);
        log.setTarget(target);
        auditRepo.save(log);
    }
}