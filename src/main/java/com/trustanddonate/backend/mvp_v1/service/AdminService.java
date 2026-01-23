package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.AdminAuditLog;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    public AdminService(StudentRequestRepository requestRepo,
                        UserRepository userRepo,
                        AuditLogService auditLogService) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
    }

    public Page<StudentRequest> getAllRequests(Pageable pageable) {
        return requestRepo.findAll(pageable);
    }
    public StudentRequest verifyRequest(Long requestId, String adminEmail) {

        // Load admin (for audit only)
        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔒 STATE RULE
        RequestStateGuard.ensureCanVerify(req.getStatus());

        req.setStatus(RequestStatus.VERIFIED);
        StudentRequest saved = requestRepo.save(req);

        auditLogService.log(
                adminEmail,
                "VERIFY_REQUEST",
                "Request ID: " + requestId
        );
        return saved;
    }
    public StudentRequest rejectRequest(Long requestId, String adminEmail) {

        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔒 STATE RULE
        RequestStateGuard.ensureCanReject(req.getStatus());

        req.setStatus(RequestStatus.REJECTED);
        StudentRequest saved = requestRepo.save(req);

        auditLogService.log(
                adminEmail,
                "REJECT_REQUEST",
                "Request ID: " + requestId
        );
        return saved;
    }

    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }
}
