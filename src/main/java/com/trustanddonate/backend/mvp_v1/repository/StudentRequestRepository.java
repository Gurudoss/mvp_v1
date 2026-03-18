package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentRequestRepository extends JpaRepository<StudentRequest, Long> {

    // ===== STUDENT =====

    @Query("SELECT r FROM StudentRequest r LEFT JOIN FETCH r.documents WHERE r.student = :student")
    List<StudentRequest> findByStudentWithDocuments(@Param("student") User student);

    @Query("SELECT r FROM StudentRequest r LEFT JOIN FETCH r.documents WHERE r.id = :id AND r.student = :student")
    Optional<StudentRequest> findByIdAndStudentWithDocuments(
            @Param("id") Long id,
            @Param("student") User student
    );

    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    Page<StudentRequest> findByStudent(User student, Pageable pageable);

    // ===== STATUS =====

    List<StudentRequest> findByStatus(RequestStatus status);

    Optional<StudentRequest> findByIdAndStatus(Long id, RequestStatus status);

    List<StudentRequest> findAllByStatusAndDeadlineBefore(
            RequestStatus status,
            LocalDate deadline
    );

    // ===== DONOR SEARCH =====

    @Query("""
        SELECT r FROM StudentRequest r
        WHERE r.status = :status
        AND (
            :search IS NULL
            OR LOWER(r.purpose) LIKE :search
        )
        AND (
            :minAmount IS NULL
            OR r.amountRequested >= :minAmount
        )
        AND (
            :maxAmount IS NULL
            OR r.amountRequested <= :maxAmount
        ) 
    """)
    Page<StudentRequest> searchForDonor(
            @Param("status") RequestStatus status,
            @Param("search") String search,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable
    );

    // ===== ADMIN SEARCH =====

    @Query("""
        SELECT r FROM StudentRequest r
        LEFT JOIN r.student s
        WHERE (
            :search IS NULL
            OR LOWER(r.purpose) LIKE :search
            OR LOWER(s.name) LIKE :search
            OR LOWER(s.email) LIKE :search
        )
        AND (
            :status IS NULL
            OR r.status = :status
        )
        AND (
            :deadlineBefore IS NULL
            OR r.deadline <= :deadlineBefore
        )
    """)
    Page<StudentRequest> findForAdmin(
            @Param("search") String search,
            @Param("status") RequestStatus status,
            @Param("deadlineBefore") LocalDate deadlineBefore,
            Pageable pageable
    );

    // ===== LOCK FOR DONATION =====

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM StudentRequest r WHERE r.id = :id")
    Optional<StudentRequest> findByIdForUpdate(@Param("id") Long id);

    Optional<StudentRequest> findByFeeReceiptPath(String feeReceiptPath);
}