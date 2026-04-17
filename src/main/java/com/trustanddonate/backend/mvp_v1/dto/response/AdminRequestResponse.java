package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class AdminRequestResponse {

    private Long id;
    private String studentName;
    private String studentEmail;

    // Student profile extras (optional enrichment)
    private String studentPhoneNumber;
    private String studentCity;
    private String studentState;

    // Education
    private String collegeName;
    private String course;
    private String year;
    private String studentIdNumber;

    // ✅ FIX: parentName + parentPhone — AdminRequestReview reads these
    // Maps from entity: guardianName → parentName, guardianPhoneNumber → parentPhone
    private String parentName;
    private String parentPhone;

    // Fee
    private BigDecimal amount;
    private BigDecimal fundedAmount;

    // Story
    private String purpose;
    // ✅ FIX: missing familyBackground + consequence — AdminRequestReview shows full story
    private String familyBackground;
    private String consequence;

    private String collegePaymentDetails;

    // ✅ FIX: String — frontend: new Date(request.deadline).toLocaleDateString()
    private String deadline;
    private String createdAt;
    private String status;
    private String urgency;
    private String rejectionReason;

   private Integer age;
private String phoneNumber;

private String collegeWebsite;
private String collegeContactNumber;
private String collegePaymentType;
private String collegeBankName;
private String collegeAccountNumber;
private String collegeIfsc;
private String collegeUpiId;
private String collegePaymentLink;
private String collegeNoticePath;
    

    // Documents
    private List<RequestDocumentResponse> documents;
    private List<RequestDocumentResponse> completionDocs;
    private String completionMessage;
    private String completedBy;

    // Verification badges (optional, for admin detail view)
    private VerificationBadgeResponse badges;

    // ✅ Pending payments for payment verification UI
    private List<AdminDonationResponse> pendingPayments;

    // ===== GETTERS & SETTERS =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getStudentPhoneNumber() { return studentPhoneNumber; }
    public void setStudentPhoneNumber(String v) { this.studentPhoneNumber = v; }

    public String getStudentCity() { return studentCity; }
    public void setStudentCity(String v) { this.studentCity = v; }

    public String getStudentState() { return studentState; }
    public void setStudentState(String v) { this.studentState = v; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getStudentIdNumber() { return studentIdNumber; }
    public void setStudentIdNumber(String v) { this.studentIdNumber = v; }

    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }

    public String getParentPhone() { return parentPhone; }
    public void setParentPhone(String parentPhone) { this.parentPhone = parentPhone; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getFamilyBackground() { return familyBackground; }
    public void setFamilyBackground(String familyBackground) { this.familyBackground = familyBackground; }

    public String getConsequence() { return consequence; }
    public void setConsequence(String consequence) { this.consequence = consequence; }

    public String getCollegePaymentDetails() { return collegePaymentDetails; }
    public void setCollegePaymentDetails(String v) { this.collegePaymentDetails = v; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public List<RequestDocumentResponse> getDocuments() { return documents; }
    public void setDocuments(List<RequestDocumentResponse> documents) { this.documents = documents; }

    public List<RequestDocumentResponse> getCompletionDocs() { return completionDocs; }
    public void setCompletionDocs(List<RequestDocumentResponse> v) { this.completionDocs = v; }

    public String getCompletionMessage() { return completionMessage; }
    public void setCompletionMessage(String completionMessage) { this.completionMessage = completionMessage; }

    public String getCompletedBy() { return completedBy; }
    public void setCompletedBy(String completedBy) { this.completedBy = completedBy; }

    public VerificationBadgeResponse getBadges() { return badges; }
    public void setBadges(VerificationBadgeResponse badges) { this.badges = badges; }

    public List<AdminDonationResponse> getPendingPayments() { return pendingPayments; }
    public void setPendingPayments(List<AdminDonationResponse> pendingPayments) { this.pendingPayments = pendingPayments; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getCollegeWebsite() { return collegeWebsite; }
    public void setCollegeWebsite(String collegeWebsite) { this.collegeWebsite = collegeWebsite;}

    public String getCollegeContactNumber() { return collegeContactNumber; }
    public void setCollegeContactNumber(String collegeContactNumber) { this.collegeContactNumber = collegeContactNumber; }

    public String getCollegePaymentType() { return collegePaymentType; }
    public void setCollegePaymentType(String collegePaymentType) { this.collegePaymentType = collegePaymentType; }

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

}