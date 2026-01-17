package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ✅ DASHBOARD
    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "ADMIN dashboard accessed";
    }

    //  VIEW ALL REQUESTS
    @GetMapping("/requests")
    public ResponseEntity<?> allRequests() {
        return ResponseEntity.ok(adminService.getAllRequests());
    }

    //  VERIFY REQUEST
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(
            @PathVariable Long id,
            Authentication authentication
    ) {
        System.out.println("AUTH NAME = " + authentication.getName());
        System.out.println("AUTHORITIES = " + authentication.getAuthorities());

        String adminEmail = authentication.getName();
        return ResponseEntity.ok(adminService.verifyRequest(id, adminEmail));
}
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> reject(
        @PathVariable Long id,
        Authentication authentication
        ) {
            String adminEmail = authentication.getName();
            return ResponseEntity.ok(
            adminService.rejectRequest(id, adminEmail)
    );
}



    // — AUDIT LOGS
    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }
}
