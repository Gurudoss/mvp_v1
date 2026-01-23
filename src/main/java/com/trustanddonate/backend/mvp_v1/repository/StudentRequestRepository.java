package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.List; 

public interface StudentRequestRepository
        extends JpaRepository<StudentRequest, Long> {

    // Student sees own requests
    Page<StudentRequest> findByStudent(User student,Pageable pageable);
    Page<StudentRequest> findByStatus(RequestStatus status,Pageable pageable);

    // Admin views by status
    Optional<StudentRequest> findByIdAndStudent(Long id,User student);
}
