package com.trustanddonate.backend.mvp_v1.dto.response;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DonorRequestResponse {

    private Long id;
    private String studentName;
    private String studentEmail;
    private BigDecimal amount;
    private BigDecimal fundedAmount;
    private String purpose;
    private String familyBackground;
    private String consequence;
    private String collegeName;
    private String course;
    private String paymentType; // UPI / BANK / LINK

    private String upiId;

    private String accountName;
    private String accountNumber;
    private String bankName;
    private String ifsc;

    private String paymentLink;
    private String deadline;
    private String status;
    private String urgency;
    private boolean paymentPending;
    private String profilePhotoPath;

    private boolean hasDonated;

    private boolean verified;

private boolean paymentRejected;

private String paymentRejectionReason;
    
    private boolean collegeVerified;
    private String collegePaymentDetails;
     private String paymentConfirmationMessage;
private String paymentConfirmationFile;

    private List<RequestDocumentResponse> completionDocs;
    private String completionMessage;
    private String completedBy;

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

    public String getFamilyBackground() { return familyBackground; }
    public void setFamilyBackground(String familyBackground) { this.familyBackground = familyBackground; }

    public String getConsequence() { return consequence; }
    public void setConsequence(String consequence) { this.consequence = consequence; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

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

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public boolean isCollegeVerified() { return collegeVerified; }
    public void setCollegeVerified(boolean collegeVerified) { this.collegeVerified = collegeVerified; }

    public String getCollegePaymentDetails() { return collegePaymentDetails; }
    public void setCollegePaymentDetails(String collegePaymentDetails) { this.collegePaymentDetails = collegePaymentDetails; }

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

    public String getProfilePhotoPath() { return profilePhotoPath; }
    public void setProfilePhotoPath(String profilePhotoPath) { this.profilePhotoPath = profilePhotoPath; }

    public boolean isPaymentPending() { return paymentPending; }
    public void setPaymentPending(boolean paymentPending) { this.paymentPending = paymentPending; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public boolean isPaymentRejected() { return paymentRejected; }
    public void setPaymentRejected(boolean paymentRejected) { this.paymentRejected = paymentRejected; }

    public String getPaymentRejectionReason() { return paymentRejectionReason; }
    public void setPaymentRejectionReason(String paymentRejectionReason) { this.paymentRejectionReason = paymentRejectionReason; }

    public boolean isHasDonated() { return hasDonated; }
    public void setHasDonated(boolean hasDonated) { this.hasDonated = hasDonated; }
}