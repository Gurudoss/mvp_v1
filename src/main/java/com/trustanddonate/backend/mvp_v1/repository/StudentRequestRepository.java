package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List; 

public interface StudentRequestRepository
        extends JpaRepository<StudentRequest, Long> {

    // Student sees own requests
    List<StudentRequest> findByStudent(User student);
    List<StudentRequest> findByStatus(RequestStatus status);

    // Admin views by status
    Optional<StudentRequest> findByIdAndStudent(Long id,User student);

    // Donor views only VERIFIED
    Optional<StudentRequest> findByIdAndStatus(Long id, RequestStatus status);
}
