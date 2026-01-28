package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class StudentRequestService {

    private final StudentRequestRepository repo;

    public StudentRequestService(StudentRequestRepository repo) {
        this.repo = repo;
    }

    // 📝 CREATE REQUEST
    public StudentRequest create(User student, CreateRequestDto dto) {

        StudentRequest r = new StudentRequest();
        r.setStudent(student);
        r.setAmountRequested(dto.amountRequested);
        r.setPurpose(dto.purpose);
        r.setDeadline(dto.deadline);
        r.setStatus(RequestStatus.CREATED);

        return repo.save(r);
    }

    // 📄 VIEW MY REQUESTS (OWNERSHIP SAFE)
    public Page<StudentRequest> getMyRequests(
            User student,
            Pageable pageable
    ) {
        return repo.findByStudent(student, pageable);
    }

    // 📄 VIEW SINGLE REQUEST (OWNERSHIP SAFE)
    public StudentRequest getMyRequestById(
            Long id,
            User student
    ) {
        return repo.findByIdAndStudent(id, student)
                .orElseThrow(() ->
                        new NotFoundException("Request not found or access denied"));
    }

    // ✏️ EDIT REQUEST (DAY 33 IMMUTABILITY RULE)
    public StudentRequest update(
            Long requestId,
            User student,
            CreateRequestDto dto
    ) {
        StudentRequest req = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() ->
                        new NotFoundException("Request not found or access denied"));

        // 🔒 LOCK AFTER CREATED
        if (req.getStatus() != RequestStatus.CREATED) {
            throw new IllegalStateException("Only CREATED requests can be edited");
        }

        req.setAmountRequested(dto.amountRequested);
        req.setPurpose(dto.purpose);
        req.setDeadline(dto.deadline);

        return repo.save(req);
    }
}
