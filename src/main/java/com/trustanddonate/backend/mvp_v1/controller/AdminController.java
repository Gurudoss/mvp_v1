package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.service.AdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/requests")
    public ResponseEntity<?> allRequests() {
        return ResponseEntity.ok(
                adminService.getAllRequests()
                        .stream()
                        .map(StudentRequestMapper::toAdmin)
                        .toList()
        );
    }

    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                adminService.verifyRequest(id, authentication.getName())
        );
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<?> reject(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                adminService.rejectRequest(id, authentication.getName())
        );
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }
}
