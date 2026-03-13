    package com.trustanddonate.backend.mvp_v1.model;

<<<<<<< HEAD
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;
=======
    import jakarta.persistence.*;
    import java.math.BigDecimal;
    import java.time.LocalDate;
    import java.time.LocalDateTime;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

    @Entity
    @Table(
        name = "student_requests",
        indexes = {
            @Index(name = "idx_request_status", columnList = "status"),
            @Index(name = "idx_request_deadline", columnList = "deadline"),
            @Index(name = "idx_request_created", columnList = "createdAt")
        }
        )

    public class StudentRequest {

<<<<<<< HEAD
    // STUDENT
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    // FUNDING
    @Column(nullable = false)
    private BigDecimal amountRequested;
=======
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "student_id", nullable = false)
        private User student;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

        @Column(nullable = false, precision =12, scale=2)
        private BigDecimal amountRequested;

        @Column(nullable = false, precision=12, scale =2)
        private BigDecimal fundedAmount = BigDecimal.ZERO;

        @Column(nullable = false, columnDefinition = "TEXT")
        private String purpose;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private RequestStatus status = RequestStatus.CREATED;

        private LocalDate deadline;

<<<<<<< HEAD
    @Column(length = 500)
    private String rejectionReason;

    private LocalDateTime verifiedAt;
    private String verifiedBy;

    // DISBURSEMENT
    private boolean disbursed;

    private String paymentProof;

    private LocalDateTime disbursedAt;

    // FINAL RECEIPT (Uploaded by ADMIN OR STUDENT)

    @Column(length = 500)
    private String feeReceiptPath;

    private String receiptUploadedBy;

    @Column(length = 1000)
    private String completionThankYouMessage;

    private LocalDateTime completedAt;

    // VERIFICATION BADGES

    private boolean collegeConfirmed;

    private boolean feeDemandLetterVerified;

    private boolean identityChecked;

    private boolean guardianContacted;

    // URGENCY

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UrgencyLevel urgency;

    // DOCUMENTS

    @OneToMany(
        mappedBy = "request",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<RequestDocument> documents = new ArrayList<>();

    // TRACKING EVENTS

    @OneToMany(
        mappedBy = "request",
        cascade = CascadeType.ALL,
        fetch = FetchType.LAZY
    )
    @JsonIgnore
    private List<RequestTracking> tracking;

    // =========================
    // GETTERS & SETTERS
    // =========================

    public Long getId() {
        return id;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public BigDecimal getAmountRequested() {
        return amountRequested;
    }

    public void setAmountRequested(BigDecimal amountRequested) {
        this.amountRequested = amountRequested;
    }

    public BigDecimal getFundedAmount() {
        return fundedAmount;
    }

    public void setFundedAmount(BigDecimal fundedAmount) {
        this.fundedAmount = fundedAmount;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public boolean isDisbursed() {
        return disbursed;
    }

    public void setDisbursed(boolean disbursed) {
        this.disbursed = disbursed;
    }

    public String getPaymentProof() {
        return paymentProof;
    }

    public void setPaymentProof(String paymentProof) {
        this.paymentProof = paymentProof;
    }

    public LocalDateTime getDisbursedAt() {
        return disbursedAt;
    }

    public void setDisbursedAt(LocalDateTime disbursedAt) {
        this.disbursedAt = disbursedAt;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public void setUrgency(UrgencyLevel urgency) {
        this.urgency = urgency;
    }

    public List<RequestDocument> getDocuments() {
        return documents;
    }

    public void setDocuments(List<RequestDocument> documents) {
        this.documents = documents;
    }

    public List<RequestTracking> getTracking() {
        return tracking;
    }

    public void setTracking(List<RequestTracking> tracking) {
        this.tracking = tracking;
    }

    public String getFeeReceiptPath() {
        return feeReceiptPath;
    }

    public void setFeeReceiptPath(String feeReceiptPath) {
        this.feeReceiptPath = feeReceiptPath;
    }

    public String getReceiptUploadedBy() {
        return receiptUploadedBy;
    }

    public void setReceiptUploadedBy(String receiptUploadedBy) {
        this.receiptUploadedBy = receiptUploadedBy;
    }

    public String getCompletionThankYouMessage() {
        return completionThankYouMessage;
    }

    public void setCompletionThankYouMessage(String completionThankYouMessage) {
        this.completionThankYouMessage = completionThankYouMessage;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public boolean isCollegeConfirmed() {
        return collegeConfirmed;
    }

    public void setCollegeConfirmed(boolean collegeConfirmed) {
        this.collegeConfirmed = collegeConfirmed;
    }

    public boolean isFeeDemandLetterVerified() {
        return feeDemandLetterVerified;
    }

    public void setFeeDemandLetterVerified(boolean feeDemandLetterVerified) {
        this.feeDemandLetterVerified = feeDemandLetterVerified;
    }

    public boolean isIdentityChecked() {
        return identityChecked;
    }

    public void setIdentityChecked(boolean identityChecked) {
        this.identityChecked = identityChecked;
    }

    public boolean isGuardianContacted() {
        return guardianContacted;
    }

    public void setGuardianContacted(boolean guardianContacted) {
        this.guardianContacted = guardianContacted;
    }
}
=======
        private LocalDateTime createdAt = LocalDateTime.now();

        // ✅ GETTERS / SETTERS

        public Long getId() { return id; }

        public User getStudent() { return student; }
        public void setStudent(User student) { this.student = student; }

        public BigDecimal getAmountRequested() { return amountRequested; }
        public void setAmountRequested(BigDecimal amountRequested) {
            this.amountRequested = amountRequested;
        }

        public BigDecimal getFundedAmount() { return fundedAmount; }
        public void setFundedAmount(BigDecimal fundedAmount) {
            this.fundedAmount = fundedAmount;
        }

        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }

        public RequestStatus getStatus() { return status; }
        public void setStatus(RequestStatus status) { this.status = status; }

        public LocalDate getDeadline() { return deadline; }
        public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

        public LocalDateTime getCreatedAt() { return createdAt; }
    }
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
