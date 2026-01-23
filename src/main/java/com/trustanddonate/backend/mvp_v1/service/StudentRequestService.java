package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;

@Service
public class StudentRequestService {

    private final StudentRequestRepository repo;

    public StudentRequestService(StudentRequestRepository repo) {
        this.repo = repo;
    }
    public StudentRequest create(User student, CreateRequestDto dto) {
        StudentRequest r = new StudentRequest();
        r.setStudent(student);
        r.setAmountRequested(dto.amountRequested);
        r.setPurpose(dto.purpose);
        r.setDeadline(dto.deadline);
        r.setStatus(RequestStatus.CREATED);
        return repo.save(r);
    }

    // 🔐 OWNERSHIP-SAFE
    public Page<StudentRequest> getMyRequests(User student,Pageable pageable) {
        return repo.findByStudent(student,pageable);
    }

    // 🔐 OWNERSHIP-SAFE
    public StudentRequest getMyRequestById(Long id, User student) {
        return repo.findByIdAndStudent(id, student)
                .orElseThrow(() ->
                        new RuntimeException("Request not found or access denied"));
    }
}
