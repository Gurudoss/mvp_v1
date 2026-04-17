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
    private String deadline;
    private String status;
    private String urgency;
    private String profilePhotoPath;
    
    private boolean collegeVerified;
    private String collegePaymentDetails;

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

    public List<RequestDocumentResponse> getCompletionDocs() { return completionDocs; }
    public void setCompletionDocs(List<RequestDocumentResponse> completionDocs) { this.completionDocs = completionDocs; }

    public String getCompletionMessage() { return completionMessage; }
    public void setCompletionMessage(String completionMessage) { this.completionMessage = completionMessage; }

    public String getCompletedBy() { return completedBy; }
    public void setCompletedBy(String completedBy) { this.completedBy = completedBy; }

    public String getProfilePhotoPath() { return profilePhotoPath; }
    public void setProfilePhotoPath(String profilePhotoPath) { this.profilePhotoPath = profilePhotoPath; }
}