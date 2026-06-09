package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentRequestRepository extends JpaRepository<StudentRequest, Long> {

    //  SecureFileController path lookups
    Optional<StudentRequest> findByFeeReceiptPath(String path);
    

    //  Student owns request checks (simple, no fetch — used for ownership checks only)
    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    //  Student LIST — JOIN FETCH student (User) so mapper can read studentName/studentEmail
    @Query("SELECT r FROM StudentRequest r JOIN FETCH r.student WHERE r.student = :student")
    Page<StudentRequest> findByStudentWithUser(
            @Param("student") User student,
            Pageable pageable
    );

    //  Eagerly loads documents to avoid LazyInitializationException
    @Query("SELECT r FROM StudentRequest r LEFT JOIN FETCH r.documents WHERE r.id = :id AND r.student = :student")
    Optional<StudentRequest> findByIdAndStudentWithDocuments(
            @Param("id") Long id,
            @Param("student") User student
    );

    //  NEW: Admin Detail View - Fetches Documents AND Donations eagerly
    @Query("""
    SELECT DISTINCT r 
    FROM StudentRequest r
    LEFT JOIN FETCH r.documents 
    LEFT JOIN FETCH r.donations
    WHERE r.id = :id
""")
Optional<StudentRequest> findByIdWithAllAssociations(@Param("id") Long id);
    //  NEW: Donor Detail View - Fetches Documents eagerly (for completion proofs)
    @Query("SELECT r FROM StudentRequest r LEFT JOIN FETCH r.documents WHERE r.id = :id")
    Optional<StudentRequest> findByIdWithDocuments(@Param("id") Long id);

    //  ScheduledTaskService — expire overdue requests
    List<StudentRequest> findAllByStatusAndDeadlineBefore(RequestStatus status, LocalDate deadline);

    //  DonorService — fetch single verified request
    Optional<StudentRequest> findByIdAndStatus(Long id, RequestStatus status);

    //  AdminService.verifyDonation — pessimistic lock to prevent race condition
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM StudentRequest r WHERE r.id = :id")
    Optional<StudentRequest> findByIdForUpdate(@Param("id") Long id);

    //  AdminService dashboard metrics
    long countByStatus(RequestStatus status);
    long countByStatusIn(List<RequestStatus> statuses);

    @Query("SELECT SUM(r.fundedAmount) FROM StudentRequest r")
    BigDecimal sumTotalFundedAmount();

    @Query("SELECT COUNT(DISTINCT r.student.id) FROM StudentRequest r " +
           "WHERE r.status IN ('FUNDED', 'PAYMENT_CONFIRMED', 'COMPLETED')")
    long countSupportedStudents();

    //  AdminService.runFraudChecks — detect duplicate phone numbers
    List<StudentRequest> findByGuardianPhoneNumber(String phoneNumber);

    // Search requests where the student's profile phone matches
    @Query("SELECT r FROM StudentRequest r JOIN r.student u JOIN StudentProfile p ON p.user = u WHERE p.phoneNumber = :phoneNumber")
    List<StudentRequest> findByStudentProfilePhoneNumber(@Param("phoneNumber") String phoneNumber);

    //  Admin search — searches studentName via r.student.name (User entity)
    @Query("SELECT r FROM StudentRequest r JOIN FETCH r.student s " +
           "WHERE (:search IS NULL OR (" +
           "  LOWER(s.name)         LIKE :search OR " +
           "  LOWER(s.email)        LIKE :search OR " +
           "  LOWER(r.purpose)      LIKE :search OR " +
           "  LOWER(r.collegeName)  LIKE :search" +
           ")) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:deadlineBefore IS NULL OR r.deadline < :deadlineBefore)")
    Page<StudentRequest> findForAdmin(
            @Param("search") String search,
            @Param("status") RequestStatus status,
            @Param("deadlineBefore") LocalDate deadlineBefore,
            Pageable pageable
    );

    //  Donor search — only VERIFIED requests visible
    @Query("SELECT r FROM StudentRequest r JOIN FETCH r.student " +
           "WHERE r.status = :status " +
           "AND (:search IS NULL OR (" +
           "  LOWER(r.purpose)     LIKE :search OR " +
           "  LOWER(r.collegeName) LIKE :search" +
           ")) " +
           "AND (:minAmount IS NULL OR r.amountRequested >= :minAmount) " +
           "AND (:maxAmount IS NULL OR r.amountRequested <= :maxAmount)")
    Page<StudentRequest> searchForDonor(
            @Param("status") RequestStatus status,
            @Param("search") String search,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable
    );
    @Query("""
SELECT r FROM StudentRequest r
LEFT JOIN FETCH r.documents
LEFT JOIN FETCH r.donations
WHERE r.id = :id
""")
Optional<StudentRequest> findByIdWithDocumentsAndDonations(
    @Param("id") Long id
);

@Query("""
SELECT r FROM StudentRequest r
WHERE r.status IN :statuses
AND (
    :search IS NULL OR
    LOWER(r.purpose) LIKE :search OR
    LOWER(r.collegeName) LIKE :search
)
AND (:minAmount IS NULL OR r.amountRequested >= :minAmount)
AND (:maxAmount IS NULL OR r.amountRequested <= :maxAmount)
ORDER BY r.createdAt DESC
""")
Page<StudentRequest> searchForDonorStatuses(
        @Param("statuses") List<RequestStatus> statuses,
        @Param("search") String search,
        @Param("minAmount") BigDecimal minAmount,
        @Param("maxAmount") BigDecimal maxAmount,
        Pageable pageable
);

    
}