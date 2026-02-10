package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.service.AdminService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;
import com.trustanddonate.backend.mvp_v1.dto.RejectRequestDto;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final RequestTrackingService trackingService;


    public AdminController(AdminService adminService,RequestTrackingService trackingService) {
        this.adminService = adminService;
        this.trackingService = trackingService;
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

    @GetMapping("/request/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(
            StudentRequestMapper.toAdmin(
            adminService.getRequestById(id)
        )
    );
}
    @GetMapping("/request/{id}/tracking")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> adminTracking(@PathVariable Long id) {
    var req = adminService.getRequestById(id);
    return ResponseEntity.ok(trackingService.getTracking(req));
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
            @RequestBody RejectRequestDto dto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                adminService.rejectRequest(id, dto.getReason(), authentication.getName())
        );
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }
}
