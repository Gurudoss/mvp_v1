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

    Optional<StudentRequest> findByFeeReceiptPath(String path);

    Optional<StudentRequest> findByProfilePhotoPath(String path);

    Optional<StudentRequest> findByFeeStructurePath(String path);

    Optional<StudentRequest> findByCollegeNoticePath(String path);

    Page<StudentRequest> findByStudent(User student, Pageable pageable);

    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    @Query("select r from StudentRequest r left join fetch r.documents where r.id = :id and r.student = :student")
    Optional<StudentRequest> findByIdAndStudentWithDocuments(@Param("id") Long id, @Param("student") User student);

    List<StudentRequest> findAllByStatusAndDeadlineBefore(RequestStatus status, LocalDate deadline);

    Optional<StudentRequest> findByIdAndStatus(Long id, RequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from StudentRequest r where r.id = :id")
    Optional<StudentRequest> findByIdForUpdate(@Param("id") Long id);

    // 🛡️ ADMIN: DASHBOARD METRICS
    long countByStatus(RequestStatus status);

    long countByStatusIn(List<RequestStatus> statuses);

    @Query("SELECT SUM(r.fundedAmount) FROM StudentRequest r")
    BigDecimal sumTotalFundedAmount();

    @Query("SELECT COUNT(DISTINCT r.student.id) FROM StudentRequest r WHERE r.status = 'FUNDED' OR r.status = 'DISBURSED' OR r.status = 'COMPLETED'")
    long countSupportedStudents();

    // 🛡️ ADMIN: FRAUD DETECTION (Find duplicates)
    List<StudentRequest> findByPhoneNumber(String phoneNumber);

    @Query("SELECT r FROM StudentRequest r JOIN StudentProfile p ON p.user = r.student WHERE " +
            "(:search IS NULL OR (LOWER(r.purpose) LIKE :search OR LOWER(r.collegeName) LIKE :search OR LOWER(p.fullName) LIKE :search)) " +
            "AND (:status IS NULL OR r.status = :status) " +
            "AND (:deadlineBefore IS NULL OR r.deadline < :deadlineBefore)")
    Page<StudentRequest> findForAdmin(@Param("search") String search, @Param("status") RequestStatus status, @Param("deadlineBefore") LocalDate deadlineBefore, Pageable pageable);

    @Query("SELECT r FROM StudentRequest r WHERE r.status = :status " +
            "AND (:search IS NULL OR (LOWER(r.purpose) LIKE :search OR LOWER(r.collegeName) LIKE :search)) " +
            "AND (:minAmount IS NULL OR r.amountRequested >= :minAmount) " +
            "AND (:maxAmount IS NULL OR r.amountRequested <= :maxAmount)")
    Page<StudentRequest> searchForDonor(@Param("status") RequestStatus status, @Param("search") String search, @Param("minAmount") BigDecimal minAmount, @Param("maxAmount") BigDecimal maxAmount, Pageable pageable);
}