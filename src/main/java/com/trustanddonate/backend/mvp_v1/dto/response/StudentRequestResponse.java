package com.trustanddonate.backend.mvp_v1.dto.response;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentRequestResponse {

    public Long id;

    public BigDecimal amountRequested;
    public BigDecimal fundedAmount;

    public String purpose;
    public RequestStatus status;

    public LocalDate deadline;

    // optional – OK for student to see their own request time
    public LocalDateTime createdAt;
}
