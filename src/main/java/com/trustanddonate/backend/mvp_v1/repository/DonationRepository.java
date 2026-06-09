    package com.trustanddonate.backend.mvp_v1.repository;

    import com.trustanddonate.backend.mvp_v1.model.Donation;
    import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
    import com.trustanddonate.backend.mvp_v1.model.User;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.Pageable;
    import org.springframework.data.repository.query.Param;

    import java.math.BigDecimal;
    import java.util.List;
    import java.util.Optional;

    public interface DonationRepository extends JpaRepository<Donation, Long> {

        // 🔹 Proof Section & Security
        Optional<Donation> findByPaymentScreenshotPath(String path);

        // 🔹 Transactions Monitoring (Admin)
        List<Donation> findByVerifiedFalse(); // Pending verification
        Page<Donation> findByVerifiedFalseAndPaymentRejectedFalse(Pageable pageable); // Pending verification (Paginated)
        List<Donation> findByRequest(StudentRequest request);
        List<Donation> findByDonor(User donor);

        // 💸 DONOR DATA: Activity Metrics (Smart + Clean)
        @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Donation d WHERE d.donor = :donor AND d.verified = true")
        BigDecimal sumTotalDonatedByDonor(@Param("donor") User donor);

        @Query("SELECT COUNT(DISTINCT d.request) FROM Donation d WHERE d.donor = :donor AND d.verified = true")
        long countStudentsSupportedByDonor(@Param("donor") User donor);

        @Query("""
        SELECT d FROM Donation d
        JOIN FETCH d.request r
        JOIN FETCH r.student
        WHERE d.verified = false
        AND d.paymentRejected = false
    """)
    Page<Donation> findUnverifiedWithRequest(Pageable pageable);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Donation d WHERE d.donor.id = :donorId AND d.verified = true")
BigDecimal getTotalDonated(@Param("donorId") Long donorId);
@Query("SELECT COUNT(DISTINCT d.request.id) FROM Donation d WHERE d.donor.id = :donorId AND d.verified = true")
Long getStudentsHelped(@Param("donorId") Long donorId);

boolean existsByTransactionId(String transactionId);

boolean existsByRequestAndDonorAndVerifiedFalse(
    StudentRequest request,
    User donor
);



}