package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface StudentRequestRepository
        extends JpaRepository<StudentRequest, Long> {

    // ================= STUDENT =================

    // Student sees only own requests (paginated)
    Page<StudentRequest> findByStudent(User student, Pageable pageable);

    // Student sees only own specific request
    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    // ================= DONOR =================

    // Donor sees only VERIFIED requests
    Page<StudentRequest> findByStatus(RequestStatus status, Pageable pageable);

    // ================= ADMIN (DAY 29) =================

    @Query("""
        SELECT r FROM StudentRequest r
        WHERE (:status IS NULL OR r.status = :status)
          AND (:deadlineBefore IS NULL OR r.deadline <= :deadlineBefore)
    """)
    Page<StudentRequest> findForAdmin(
            @Param("deadlineBefore") LocalDate deadlineBefore,
            @Param("status") RequestStatus status,
            Pageable pageable
    );
}
