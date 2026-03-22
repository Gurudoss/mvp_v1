package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;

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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // STUDENT
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    // FUNDING
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountRequested;

    // 1️⃣ Basic Identity (Snapshot)
    private Integer age;
    private String phoneNumber;

    // 1️⃣ Education Details (Moved from Profile)
    private String collegeName;
    private String course;
    private String year; // e.g. "1st", "Final"
    private String studentIdNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fundedAmount = BigDecimal.ZERO;

    // 4️⃣ Fee Details Context
    @Column(precision = 12, scale = 2)
    private BigDecimal totalFees;
    private String feeStructurePath; // 🔹 Fee Info: Explicit file for fee structure

    // 5️⃣ College Verification & Payment
    private String collegePaymentType; // "BANK" or "LINK" or "UPI"
    @Column(columnDefinition = "TEXT")
    private String collegePaymentDetails; // Generic text field for details
    private String collegeWebsite;
    private String collegeContactNumber;
    private String collegeBankName;
    private String collegeAccountNumber;
    private String collegeIfsc;
    private String collegeUpiId;
    private String linkedInProfile; // Added per requirement
    private String collegePaymentLink;
    private String collegeNoticePath; // 🔹 Verification: College Notice / Fee Portal Receipt

    // 📷 Profile Photo (Optional but powerful)
    private String profilePhotoPath;

    // 8️⃣ Story / Context
    @Column(nullable = false, columnDefinition = "TEXT")
    private String purpose; // Reason for request
    @Column(columnDefinition = "TEXT")
    private String familyBackground;
    @Column(columnDefinition = "TEXT")
    private String consequence;

    // Section 5: Declaration
    private boolean declarationConfirmed;
    
    // Consents
    private Boolean contactConsent; // Added per requirement

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.CREATED;

    private LocalDate deadline;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // REJECTION
    @Column(length = 500)
    private String rejectionReason;

    private LocalDateTime verifiedAt;
    private String verifiedBy;

    // DISBURSEMENT
    private boolean disbursed;
    private String paymentProof;
    private LocalDateTime disbursedAt;

    // FINAL RECEIPT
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
    
    // Admin Flags (Specific naming from requirement)
    private Boolean isStudentVerified;
    private Boolean isParentVerified;
    private Boolean isCollegeVerified;

    private String guardianName;
    private String guardianPhoneNumber;

    // URGENCY
    @Enumerated(EnumType.STRING)
    private UrgencyLevel urgency;

    // 🛡️ FRAUD DETECTION FLAGS (Admin Data)
    private boolean duplicatePhoneFlag;
    private boolean duplicateDocumentFlag;
    private boolean suspiciousActivityFlag;

    @Column(columnDefinition = "TEXT")
    private String verificationNotes; // 🔹 Admin Verification Notes

    // DOCUMENTS
    @OneToMany(
            mappedBy = "request",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<RequestDocument> documents = new ArrayList<>();

    // TRACKING
    @OneToMany(
            mappedBy = "request",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    @JsonIgnore
    private List<RequestTracking> tracking;

    // ===== GETTERS & SETTERS =====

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
        // Fix: Do not replace the PersistentBag collection wrapper if it exists.
        // This prevents "collection was no longer referenced" Hibernate errors.
        if (this.documents == null) {
            this.documents = documents;
        } else if (this.documents != documents) {
            this.documents.clear();
            if (documents != null) {
                this.documents.addAll(documents);
            }
        }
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
    
    // Mapped parentVerified to isParentVerified for backward compatibility if needed, 
    // or just use the new fields.
    public void setParentVerified(boolean parentVerified) { this.isParentVerified = parentVerified; }
    public boolean isParentVerified() { return isParentVerified != null && isParentVerified; }

    public Boolean getIsStudentVerified() { return isStudentVerified; }
    public void setIsStudentVerified(Boolean isStudentVerified) { this.isStudentVerified = isStudentVerified; }

    public Boolean getIsParentVerified() { return isParentVerified; }
    public void setIsParentVerified(Boolean isParentVerified) { this.isParentVerified = isParentVerified; }

    public Boolean getIsCollegeVerified() { return isCollegeVerified; }
    public void setIsCollegeVerified(Boolean isCollegeVerified) { this.isCollegeVerified = isCollegeVerified; }

    public String getLinkedInProfile() { return linkedInProfile; }
    public void setLinkedInProfile(String linkedInProfile) { this.linkedInProfile = linkedInProfile; }

    public Boolean getContactConsent() { return contactConsent; }
    public void setContactConsent(Boolean contactConsent) { this.contactConsent = contactConsent; }

    public void setGuardianContacted(boolean guardianContacted) {
        this.guardianContacted = guardianContacted;
    }
    
    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }
    
    public String getGuardianPhoneNumber() { return guardianPhoneNumber; }
    public void setGuardianPhoneNumber(String guardianPhoneNumber) { this.guardianPhoneNumber = guardianPhoneNumber; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public BigDecimal getTotalFees() { return totalFees; }
    public void setTotalFees(BigDecimal totalFees) { this.totalFees = totalFees; }

    public String getCollegePaymentType() { return collegePaymentType; }
    public void setCollegePaymentType(String collegePaymentType) { this.collegePaymentType = collegePaymentType; }

    public String getCollegePaymentDetails() { return collegePaymentDetails; }
    public void setCollegePaymentDetails(String collegePaymentDetails) { this.collegePaymentDetails = collegePaymentDetails; }

    public String getCollegeWebsite() { return collegeWebsite; }
    public void setCollegeWebsite(String collegeWebsite) { this.collegeWebsite = collegeWebsite; }

    public String getCollegeContactNumber() { return collegeContactNumber; }
    public void setCollegeContactNumber(String collegeContactNumber) { this.collegeContactNumber = collegeContactNumber; }

    public String getCollegeBankName() { return collegeBankName; }
    public void setCollegeBankName(String collegeBankName) { this.collegeBankName = collegeBankName; }

    public String getCollegeAccountNumber() { return collegeAccountNumber; }
    public void setCollegeAccountNumber(String collegeAccountNumber) { this.collegeAccountNumber = collegeAccountNumber; }

    public String getCollegeIfsc() { return collegeIfsc; }
    public void setCollegeIfsc(String collegeIfsc) { this.collegeIfsc = collegeIfsc; }

    public String getCollegeUpiId() { return collegeUpiId; }
    public void setCollegeUpiId(String collegeUpiId) { this.collegeUpiId = collegeUpiId; }

    public String getCollegePaymentLink() { return collegePaymentLink; }
    public void setCollegePaymentLink(String collegePaymentLink) { this.collegePaymentLink = collegePaymentLink; }

    public String getCollegeNoticePath() { return collegeNoticePath; }
    public void setCollegeNoticePath(String collegeNoticePath) { this.collegeNoticePath = collegeNoticePath; }

    public String getProfilePhotoPath() { return profilePhotoPath; }
    public void setProfilePhotoPath(String profilePhotoPath) { this.profilePhotoPath = profilePhotoPath; }

    public String getFamilyBackground() { return familyBackground; }
    public void setFamilyBackground(String familyBackground) { this.familyBackground = familyBackground; }

    public String getConsequence() { return consequence; }
    public void setConsequence(String consequence) { this.consequence = consequence; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getStudentIdNumber() { return studentIdNumber; }
    public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }

    public boolean isDeclarationConfirmed() { return declarationConfirmed; }
    public void setDeclarationConfirmed(boolean declarationConfirmed) { this.declarationConfirmed = declarationConfirmed; }

    public String getFeeStructurePath() { return feeStructurePath; }
    public void setFeeStructurePath(String feeStructurePath) { this.feeStructurePath = feeStructurePath; }

    public boolean isDuplicatePhoneFlag() { return duplicatePhoneFlag; }
    public void setDuplicatePhoneFlag(boolean duplicatePhoneFlag) { this.duplicatePhoneFlag = duplicatePhoneFlag; }
    public boolean isDuplicateDocumentFlag() { return duplicateDocumentFlag; }
    public void setDuplicateDocumentFlag(boolean duplicateDocumentFlag) { this.duplicateDocumentFlag = duplicateDocumentFlag; }
    public boolean isSuspiciousActivityFlag() { return suspiciousActivityFlag; }
    public void setSuspiciousActivityFlag(boolean suspiciousActivityFlag) { this.suspiciousActivityFlag = suspiciousActivityFlag; }
    public String getVerificationNotes() { return verificationNotes; }
    public void setVerificationNotes(String verificationNotes) { this.verificationNotes = verificationNotes; }
}