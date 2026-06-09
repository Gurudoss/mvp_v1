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
    private String paymentType;
private String upiId;

private String accountName;
private String accountNumber;
private String bankName;
private String ifsc;

private String paymentLink;
    private String status;

    // ✅ FIX: String — frontend: new Date(request.deadline).toLocaleDateString()
    private String deadline;
    private String createdAt;
    private String urgency;

    private List<RequestDocumentResponse> documents;
     private String paymentConfirmationMessage;
private String paymentConfirmationFile;
    private List<RequestDocumentResponse> completionDocs;
    private String completionMessage;
    private String completedBy;
    private String rejectionReason;

    // Extended fields
    private String collegeName;
    private String course;
    private String parentName;
    private String parentPhoneNumber;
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

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }

    public String getPaymentLink() { return paymentLink; }
    public void setPaymentLink(String paymentLink) { this.paymentLink = paymentLink; }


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

    public String getPaymentConfirmationMessage() { return paymentConfirmationMessage; }
    public void setPaymentConfirmationMessage(String paymentConfirmationMessage) { this.paymentConfirmationMessage = paymentConfirmationMessage; }

    public String getPaymentConfirmationFile() { return paymentConfirmationFile; }
    public void setPaymentConfirmationFile(String paymentConfirmationFile) { this.paymentConfirmationFile = paymentConfirmationFile; }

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

    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }

    public String getParentPhoneNumber() { return parentPhoneNumber; }
    public void setParentPhoneNumber(String parentPhoneNumber) { this.parentPhoneNumber = parentPhoneNumber; }

    public String getStudentIdNumber() { return studentIdNumber; }
    public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }

}