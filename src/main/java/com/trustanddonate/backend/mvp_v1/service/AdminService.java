package com.trustanddonate.backend.mvp_v1.service;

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
import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    public AdminService(
            StudentRequestRepository requestRepo,
            UserRepository userRepo,
            AuditLogService auditLogService
    ) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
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

    // ================= VERIFY REQUEST =================
    public StudentRequest verifyRequest(Long requestId, String adminEmail) {

        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        // 🔒 State machine validation
        RequestStateGuard.ensureCanVerify(request.getStatus());

        request.setStatus(RequestStatus.VERIFIED);
        StudentRequest saved = requestRepo.save(request);

        auditLogService.log(
                adminEmail,
                "VERIFY_REQUEST",
                "Request ID: " + requestId
        );

        return saved;
    }

    // ================= REJECT REQUEST =================
    public StudentRequest rejectRequest(Long requestId, String adminEmail) {

        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        StudentRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔒 State machine validation
        RequestStateGuard.ensureCanReject(request.getStatus());

        request.setStatus(RequestStatus.REJECTED);
        StudentRequest saved = requestRepo.save(request);

        auditLogService.log(
                adminEmail,
                "REJECT_REQUEST",
                "Request ID: " + requestId
        );

        return saved;
    }

    // ================= AUDIT LOGS =================
    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }
}
