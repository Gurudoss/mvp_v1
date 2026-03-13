package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;

public class DonorRequestResponse {

<<<<<<< HEAD
    private Long id;
    private String studentName;
    private BigDecimal amountRequested;
    private BigDecimal fundedAmount;
    private String purpose;
    private LocalDate deadline;
    private RequestStatus status;
    private UrgencyLevel urgency;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public BigDecimal getAmountRequested() { return amountRequested; }
    public void setAmountRequested(BigDecimal amountRequested) { this.amountRequested = amountRequested; }

    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public UrgencyLevel getUrgency() { return urgency; }
    public void setUrgency(UrgencyLevel urgency) { this.urgency = urgency; }
=======
    public Long id;
    public String studentName;
    public BigDecimal amountRequested;
    public BigDecimal fundedAmount;
    public String purpose;
    public String urgency;
    public RequestStatus status;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
}
