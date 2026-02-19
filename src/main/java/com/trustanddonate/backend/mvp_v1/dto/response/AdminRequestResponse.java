package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;
import com.trustanddonate.backend.mvp_v1.dto.response.RequestDocumentResponse;

public class AdminRequestResponse {

    private Long id;
    private String studentName;
    private String studentEmail;
    private BigDecimal amountRequested;
    private BigDecimal fundedAmount;
    private String purpose;
    private RequestStatus status;
    private LocalDate deadline;
    private LocalDateTime requestCreatedAt;
    private UrgencyLevel urgency;
    private List<RequestDocumentResponse> documents;
    private String rejectionReason;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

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

    public LocalDateTime getRequestCreatedAt() { return requestCreatedAt; }
    public void setRequestCreatedAt(LocalDateTime requestCreatedAt) { this.requestCreatedAt = requestCreatedAt; }

    public UrgencyLevel getUrgency() { return urgency; }
    public void setUrgency(UrgencyLevel urgency) { this.urgency = urgency; }

    public List<RequestDocumentResponse> getDocuments() {return documents;}
    public void setDocuments(List<RequestDocumentResponse> documents) {this.documents = documents;}

    public String getRejectionReason() {return rejectionReason;}
    public void setRejectionReason(String rejectionReason) {this.rejectionReason = rejectionReason;}
}
