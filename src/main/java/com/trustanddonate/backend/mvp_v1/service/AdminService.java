package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.AdminAuditLog;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;
    private final RequestTrackingService trackingService;

    public AdminService(StudentRequestRepository requestRepo,
                        UserRepository userRepo,
                        AuditLogService auditLogService,
                        RequestTrackingService trackingService) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
        this.trackingService = trackingService;
    }

    // =========================
    // GET ALL REQUESTS
    // =========================
    public List<StudentRequest> getAllRequests() {
        return requestRepo.findAll();
    }

    // =========================
    // GET REQUEST BY ID
    // =========================
    public StudentRequest getRequestById(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    // =========================
    // VERIFY REQUEST
    // =========================
    public StudentRequest verifyRequest(Long requestId, String adminEmail) {

        // ensure admin exists
        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // load request
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // state rule
        RequestStateGuard.ensureCanVerify(req.getStatus());

        // update status
        req.setStatus(RequestStatus.VERIFIED);


        // save
        StudentRequest saved = requestRepo.save(req);

        // audit log
        auditLogService.log(adminEmail, "VERIFY_REQUEST", "Request ID: " + requestId);

        // tracking timeline
        trackingService.track(
                saved,
                RequestStatus.VERIFIED,
                "ADMIN",
                "Request verified by admin"
        );

        return saved;
    }

    // =========================
    // REJECT REQUEST
    // =========================
    public StudentRequest rejectRequest(Long requestId, String reason, String adminEmail) {

        // ensure admin exists
        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // load request
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // state rule
        RequestStateGuard.ensureCanReject(req.getStatus());

        // update status
        req.setStatus(RequestStatus.REJECTED);

        // store rejection reason (IMPORTANT for transparency)
        req.setRejectionReason(reason);

        // save
        StudentRequest saved = requestRepo.save(req);

        // audit log
        auditLogService.log(adminEmail, "REJECT_REQUEST", "Request ID: " + requestId);

        // tracking timeline
        trackingService.track(
                saved,
                RequestStatus.REJECTED,
                "ADMIN",
                "Rejected: " + reason
        );

        return saved;
    }

    // =========================
    // AUDIT LOGS
    // =========================
    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }
}
