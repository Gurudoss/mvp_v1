package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // null for anonymous donors (public page donations)
    @ManyToOne
    @JoinColumn(name = "donor_id", nullable = true)
    private User donor;

    @ManyToOne
    @JoinColumn(name = "request_id", nullable = false)
    private StudentRequest request;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_id")
    private String transactionId;

    private LocalDateTime donatedAt = LocalDateTime.now();

    private String paymentScreenshotPath;

    // false = pending admin verification, true = verified
    private boolean verified = false;

    // ✅ NEW — for anonymous donors from the public page
    // PublicService.submitDonation() sets these when donor is not logged in
    @Column(name = "anonymous_donor_name")
    private String anonymousDonorName;

    @Column(name = "anonymous_donor_email")
    private String anonymousDonorEmail;

    private String note; // for admin notes on partial acceptance, rejections, etc.

private boolean paymentRejected;

@Column(length = 500)
private String paymentRejectionReason;

private LocalDateTime rejectedAt;

private String rejectedBy;

     // ===== CONSTRUCTORS =====

    // ===== GETTERS & SETTERS =====

    public Long getId() { return id; }

    public User getDonor() { return donor; }
    public void setDonor(User donor) { this.donor = donor; }

    public StudentRequest getRequest() { return request; }
    public void setRequest(StudentRequest request) { this.request = request; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public LocalDateTime getDonatedAt() { return donatedAt; }
    public LocalDateTime getCreatedAt() { return donatedAt; } // alias

    public String getPaymentScreenshotPath() { return paymentScreenshotPath; }
    public void setPaymentScreenshotPath(String paymentScreenshotPath) {
        this.paymentScreenshotPath = paymentScreenshotPath;
    }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    // ✅ Anonymous donor fields
    public String getAnonymousDonorName() { return anonymousDonorName; }
    public void setAnonymousDonorName(String anonymousDonorName) {
        this.anonymousDonorName = anonymousDonorName;
    }

    public String getAnonymousDonorEmail() { return anonymousDonorEmail; }
    public void setAnonymousDonorEmail(String anonymousDonorEmail) {
        this.anonymousDonorEmail = anonymousDonorEmail;
    }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public boolean isPaymentRejected() { return paymentRejected; }
    public void setPaymentRejected(boolean paymentRejected) { this.paymentRejected = paymentRejected; }

    public String getPaymentRejectionReason() { return paymentRejectionReason; }
    public void setPaymentRejectionReason(String paymentRejectionReason) { this.paymentRejectionReason = paymentRejectionReason; }

    public LocalDateTime getRejectedAt() { return rejectedAt; }
    public void setRejectedAt(LocalDateTime rejectedAt) { this.rejectedAt = rejectedAt; }

    public String getRejectedBy() { return rejectedBy; }
    public void setRejectedBy(String rejectedBy) { this.rejectedBy = rejectedBy; }


}