package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.HashSet;
import java.util.Set;
@Entity
@Table(
    name = "student_requests",
    indexes = {
        @Index(name = "idx_request_status",   columnList = "status"),
        @Index(name = "idx_request_deadline",  columnList = "deadline"),
        @Index(name = "idx_request_created",   columnList = "createdAt")
    }
)
public class StudentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountRequested;

    private Integer age;

    private String collegeName;
    private String course;
    private String year;

    @Column(name = "student_id_number")
    private String studentIdNumber;
    private String phoneNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fundedAmount = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalFees;

    private String feeStructurePath;

    private String collegePaymentType;

    @Column(columnDefinition = "TEXT")
    private String collegePaymentDetails;

    private String collegeWebsite;
    private String collegeContactNumber;
    private String collegeBankName;
    private String collegeAccountNumber;
    private String collegeIfsc;
    private String collegeUpiId;
    private String collegePaymentLink;
    private String collegeNoticePath;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String purpose;

    @Column(columnDefinition = "TEXT")
    private String familyBackground;

    @Column(columnDefinition = "TEXT")
    private String consequence;

    private boolean declarationConfirmed;

    // FIX: Boolean wrapper (not primitive) — allows null from DB/setter
    private Boolean contactConsent = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.CREATED;

    private LocalDate deadline;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(length = 500)
    private String rejectionReason;

    private LocalDateTime verifiedAt;
    private String verifiedBy;
    private String paymentProof;
    private LocalDateTime paymentConfirmedAt;

    @Column(length = 500)
    private String feeReceiptPath;

    private String receiptUploadedBy;
    private String completedBy;

    @Column(length = 1000)
    private String completionMessage;

    private LocalDateTime completedAt;

    // Verification badges
    private boolean collegeConfirmed;
    private boolean feeDemandLetterVerified;
    private boolean identityChecked;
    private boolean guardianContacted;

    //  FIX: Boolean wrapper for all three — setters accept Boolean,
    // primitive boolean cannot hold null which causes NullPointerException
    // when AdminService calls setIsStudentVerified(someNullableValue)
    @Column(name = "is_student_verified", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isStudentVerified = false;

    @Column(name = "is_parent_verified", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isParentVerified = false;

    @Column(name = "is_college_verified", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isCollegeVerified = false;

    private String guardianName;
    private String guardianPhoneNumber;

    @Enumerated(EnumType.STRING)
    private UrgencyLevel urgency;

    private boolean duplicatePhoneFlag;
    private boolean duplicateDocumentFlag;
    private boolean suspiciousActivityFlag;

    @Column(columnDefinition = "TEXT")
    private String verificationNotes;

    @OneToMany(
        mappedBy = "request",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private Set<RequestDocument> documents = new HashSet<>();

    @OneToMany(
        mappedBy = "request",
        cascade = CascadeType.ALL,
        fetch = FetchType.LAZY
    )
    @JsonIgnore
    private List<RequestTracking> tracking;

    @OneToMany(
        mappedBy = "request",
        cascade = CascadeType.ALL,
        fetch = FetchType.LAZY
    )
    @JsonIgnore
    private Set<Donation> donations = new HashSet<>();

    

    // ===== GETTERS & SETTERS =====

    public Long getId() { return id; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public BigDecimal getAmountRequested() { return amountRequested; }
    public void setAmountRequested(BigDecimal amountRequested) { this.amountRequested = amountRequested; }

    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getPaymentProof() { return paymentProof; }
    public void setPaymentProof(String paymentProof) { this.paymentProof = paymentProof; }

    public LocalDateTime getPaymentConfirmedAt() { return paymentConfirmedAt; }
    public void setPaymentConfirmedAt(LocalDateTime paymentConfirmedAt) { this.paymentConfirmedAt = paymentConfirmedAt; }

    public UrgencyLevel getUrgency() { return urgency; }
    public void setUrgency(UrgencyLevel urgency) { this.urgency = urgency; }

    public Set<RequestDocument> getDocuments() { return documents; }
    public void setDocuments(Set<RequestDocument> documents) {
        if (this.documents == null) {
            this.documents = documents;
        } else if (this.documents != documents) {
            this.documents.clear();
            if (documents != null) this.documents.addAll(documents);
        }
    }

    public List<RequestTracking> getTracking() { return tracking; }
    public void setTracking(List<RequestTracking> tracking) { this.tracking = tracking; }

    public Set<Donation> getDonations() { return donations; }
    public void setDonations(Set<Donation> donations) { this.donations = donations; }

    public String getFeeReceiptPath() { return feeReceiptPath; }
    public void setFeeReceiptPath(String feeReceiptPath) { this.feeReceiptPath = feeReceiptPath; }

    public String getReceiptUploadedBy() { return receiptUploadedBy; }
    public void setReceiptUploadedBy(String receiptUploadedBy) { this.receiptUploadedBy = receiptUploadedBy; }

    public String getCompletedBy() { return completedBy; }
    public void setCompletedBy(String completedBy) { this.completedBy = completedBy; }

    public String getCompletionMessage() { return completionMessage; }
    public void setCompletionMessage(String completionMessage) { this.completionMessage = completionMessage; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public boolean isCollegeConfirmed() { return collegeConfirmed; }
    public void setCollegeConfirmed(boolean collegeConfirmed) { this.collegeConfirmed = collegeConfirmed; }

    public boolean isFeeDemandLetterVerified() { return feeDemandLetterVerified; }
    public void setFeeDemandLetterVerified(boolean feeDemandLetterVerified) { this.feeDemandLetterVerified = feeDemandLetterVerified; }

    public boolean isIdentityChecked() { return identityChecked; }
    public void setIdentityChecked(boolean identityChecked) { this.identityChecked = identityChecked; }

    public boolean isGuardianContacted() { return guardianContacted; }
    public void setGuardianContacted(boolean guardianContacted) { this.guardianContacted = guardianContacted; }

    // ✅ isStudentVerified — Boolean wrapper
    public Boolean getIsStudentVerified() { return isStudentVerified; }
    public void setIsStudentVerified(Boolean isStudentVerified) {
        this.isStudentVerified = isStudentVerified != null ? isStudentVerified : false;
    }

    // ✅ isParentVerified — Boolean wrapper
    public Boolean getIsParentVerified() { return isParentVerified; }
    public void setIsParentVerified(Boolean isParentVerified) {
        this.isParentVerified = isParentVerified != null ? isParentVerified : false;
    }
    public boolean isParentVerified() { return Boolean.TRUE.equals(isParentVerified); }
    public void setParentVerified(boolean parentVerified) { this.isParentVerified = parentVerified; }

    // ✅ isCollegeVerified — Boolean wrapper
    public Boolean getIsCollegeVerified() { return isCollegeVerified; }
    public void setIsCollegeVerified(Boolean isCollegeVerified) {
        this.isCollegeVerified = isCollegeVerified != null ? isCollegeVerified : false;
    }
    // ✅ isCollegeVerified() — safe null check, used by mapper toDonor()
    public boolean isCollegeVerified() { return Boolean.TRUE.equals(isCollegeVerified); }

    // ✅ contactConsent — Boolean wrapper
    public Boolean getContactConsent() { return contactConsent; }
    public void setContactConsent(Boolean contactConsent) {
        this.contactConsent = contactConsent != null ? contactConsent : false;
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