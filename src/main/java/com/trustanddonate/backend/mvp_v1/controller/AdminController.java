package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.service.AdminService;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // 🔍 ADMIN SEARCH (DAY 30)
    @GetMapping("/requests")
    public ResponseEntity<?> searchRequests(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) LocalDate deadlineBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        size = Math.min(size, 50);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        return ResponseEntity.ok(
                adminService
                        .searchRequests(search, status, deadlineBefore, pageable)
                        .map(StudentRequestMapper::toAdmin)
        );
    }

    // ✅ VERIFY
    @PostMapping("/verify/{id}")
    public ResponseEntity<?> verify(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                adminService.verifyRequest(id, authentication.getName())
        );
    }

    // ❌ REJECT
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> reject(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                adminService.rejectRequest(id, authentication.getName())
        );
    }

    // 🧾 AUDIT LOGS
    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }
}
