package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import org.springframework.stereotype.Service;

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
}
