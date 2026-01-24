package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface StudentRequestRepository extends JpaRepository<StudentRequest, Long> {

    // ================= STUDENT =================
    Page<StudentRequest> findByStudent(User student, Pageable pageable);
    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    // ================= DONOR SEARCH =================
    @Query("""
        SELECT r FROM StudentRequest r
        WHERE r.status = 'VERIFIED'
          AND (:search IS NULL OR LOWER(r.purpose) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:minAmount IS NULL OR r.amountRequested >= :minAmount)
          AND (:maxAmount IS NULL OR r.amountRequested <= :maxAmount)
    """)
    Page<StudentRequest> searchForDonor(
            @Param("search") String search,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable
    );

    // ================= ADMIN SEARCH (POSTGRES SAFE) =================
    @Query("""
        SELECT r FROM StudentRequest r
        JOIN r.student s
        WHERE
          (
            :search IS NULL OR
            LOWER(r.purpose) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%'))
          )
          AND (
            :status IS NULL OR r.status = :status
          )
          AND (
            CAST(:deadlineBefore AS date) IS NULL
            OR r.deadline <= CAST(:deadlineBefore AS date)
          )
    """)
    Page<StudentRequest> findForAdmin(
            @Param("search") String search,
            @Param("status") RequestStatus status,
            @Param("deadlineBefore") LocalDate deadlineBefore,
            Pageable pageable
    );
}
