package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentRequestService {

    private final StudentRequestRepository repo;

    public StudentRequestService(StudentRequestRepository repo) {
        this.repo = repo;
    }

    // CREATE (already done)
    public StudentRequest create(User student, CreateRequestDto dto) {
        StudentRequest r = new StudentRequest();
        r.setStudent(student);
        r.setAmountRequested(dto.amountRequested);
        r.setPurpose(dto.purpose);
        r.setDeadline(dto.deadline);
        r.setStatus(RequestStatus.CREATED);
        return repo.save(r);
    }

    // READ — student sees only own requests
    public List<StudentRequest> getMyRequests(User student) {
        return repo.findByStudent(student);
    }

    // READ — admin sees requests by status
    public List<StudentRequest> getByStatus(RequestStatus status) {
        return repo.findByStatus(status);
    }

    // READ — internal fetch by ID (used later)
    public StudentRequest getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }
}
