package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface StudentRequestRepository
        extends JpaRepository<StudentRequest, Long> {

    // ================= STUDENT =================

    Page<StudentRequest> findByStudent(User student, Pageable pageable);

    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    // ================= DONOR SEARCH =================

    @Query("""
        SELECT r FROM StudentRequest r
        WHERE r.status = 'VERIFIED'
          AND (
              :search IS NULL
              OR r.purpose ILIKE CONCAT('%', CAST(:search AS text), '%')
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
            @Param("search") String search,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable
    );

    // ================= ADMIN SEARCH =================

    @Query("""
        SELECT r FROM StudentRequest r
        JOIN r.student s
        WHERE (
            :search IS NULL
            OR r.purpose ILIKE CONCAT('%', CAST(:search AS text), '%')
            OR s.name ILIKE CONCAT('%', CAST(:search AS text), '%')
            OR s.email ILIKE CONCAT('%', CAST(:search AS text), '%')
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
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM StudentRequest r WHERE r.id = :id")
    Optional<StudentRequest> findByIdForUpdate(@Param("id") Long id);

}
