package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class StudentRequestResponse {

    private Long id;
    private String studentName;
    private String studentEmail;

    // ✅ frontend reads request.amount
    private BigDecimal amount;
    private BigDecimal fundedAmount;

    private String purpose;
    private String status;

    // ✅ FIX: String — frontend: new Date(request.deadline).toLocaleDateString()
    private String deadline;
    private String createdAt;
    private String urgency;

    private List<RequestDocumentResponse> documents;
    private List<RequestDocumentResponse> completionDocs;
    private String completionMessage;
    private String completedBy;
    private String rejectionReason;

    // Extended fields
    private String collegeName;
    private String course;
    private String familyBackground;
    private String consequence;
    private String collegePaymentDetails;
    private String parentName;
    private String parentPhone;
    private String studentIdNumber;

    // ===== GETTERS & SETTERS =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public List<RequestDocumentResponse> getDocuments() { return documents; }
    public void setDocuments(List<RequestDocumentResponse> documents) { this.documents = documents; }

    public List<RequestDocumentResponse> getCompletionDocs() { return completionDocs; }
    public void setCompletionDocs(List<RequestDocumentResponse> completionDocs) { this.completionDocs = completionDocs; }

    public String getCompletionMessage() { return completionMessage; }
    public void setCompletionMessage(String completionMessage) { this.completionMessage = completionMessage; }

    public String getCompletedBy() { return completedBy; }
    public void setCompletedBy(String completedBy) { this.completedBy = completedBy; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getFamilyBackground() { return familyBackground; }
    public void setFamilyBackground(String familyBackground) { this.familyBackground = familyBackground; }

    public String getConsequence() { return consequence; }
    public void setConsequence(String consequence) { this.consequence = consequence; }

    public String getCollegePaymentDetails() { return collegePaymentDetails; }
    public void setCollegePaymentDetails(String collegePaymentDetails) { this.collegePaymentDetails = collegePaymentDetails; }

    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }

    public String getParentPhone() { return parentPhone; }
    public void setParentPhone(String parentPhone) { this.parentPhone = parentPhone; }

    public String getStudentIdNumber() { return studentIdNumber; }
    public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }

}