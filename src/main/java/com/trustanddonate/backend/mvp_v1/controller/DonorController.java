package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donor")
@PreAuthorize("hasRole('DONOR')")
public class DonorController {

    private final StudentRequestRepository requestRepo;

    public DonorController(StudentRequestRepository requestRepo) {
        this.requestRepo = requestRepo;
    }

    // ✅ Donor can see VERIFIED requests only
    @GetMapping("/requests")
    public List<StudentRequest> viewVerifiedRequests() {
        return requestRepo.findByStatus(RequestStatus.VERIFIED);
    }
}
