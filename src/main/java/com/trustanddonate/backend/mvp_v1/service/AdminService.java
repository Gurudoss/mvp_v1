package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.AdminAuditLog;   
import com.trustanddonate.backend.mvp_v1.repository.AdminAuditLogRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.stereotype.Service;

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

    public List<StudentRequest> getAllRequests() {
        return requestRepo.findAll();
    }

    public StudentRequest verifyRequest(Long requestId, String adminEmail) {

        // 1️⃣ Load admin user
        User admin = userRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // 2️⃣ Role check
        if (admin.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only ADMIN can verify requests");
        }

        // 3️⃣ Load request
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.CREATED) {
            throw new IllegalStateException("Request already processed");
        }

        // 4️⃣ Update state
        req.setStatus(RequestStatus.VERIFIED);
        StudentRequest saved = requestRepo.save(req);

        auditLogService.log(
                adminEmail,
                "VERIFY_REQUEST",
                "Request ID: " + requestId
        );
        return saved;
    }

    public List<AdminAuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }       
}
