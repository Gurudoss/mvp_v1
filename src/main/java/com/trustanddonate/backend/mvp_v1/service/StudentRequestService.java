package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;
import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudentRequestService {

    private final StudentRequestRepository repo;
    private final RequestTrackingService trackingService;

    public StudentRequestService(
            StudentRequestRepository repo,
            RequestTrackingService trackingService) {
        this.repo = repo;
        this.trackingService = trackingService;
    }

    // =========================
    // CREATE REQUEST
    // =========================
    public StudentRequest create(User student, CreateRequestDto dto) {

        // 1️⃣ Validate deadline
        if (dto.getDeadline() == null) {
            throw new IllegalArgumentException("Deadline is required");
        }

        if (dto.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline cannot be in the past");
        }

        // 2️⃣ Create entity
        StudentRequest r = new StudentRequest();
        r.setStudent(student);
        r.setAmountRequested(dto.amountRequested);
        r.setPurpose(dto.purpose);
        r.setDeadline(dto.getDeadline());
        r.setStatus(RequestStatus.CREATED);

        // 3️⃣ Calculate priority from deadline
      

        // 4️⃣ Save to DB
        StudentRequest savedRequest = repo.save(r);

        // 5️⃣ Tracking timeline
        trackingService.track(
                savedRequest,
                RequestStatus.CREATED,
                "STUDENT",
                "Request created by student"
        );

        return savedRequest;
    }

    // =========================
    // GET MY REQUESTS
    // =========================
    public List<StudentRequest> getMyRequests(User student) {
        return repo.findByStudent(student);
    }

    // =========================
    // GET SINGLE REQUEST (OWNERSHIP SAFE)
    // =========================
    public StudentRequest getMyRequestById(Long id, User student) {
        return repo.findByIdAndStudent(id, student)
                .orElseThrow(() ->
                        new RuntimeException("Request not found or access denied"));
    }
}
