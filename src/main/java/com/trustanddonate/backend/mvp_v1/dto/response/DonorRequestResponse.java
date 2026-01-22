package com.trustanddonate.backend.mvp_v1.dto.response;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DonorRequestResponse {

    public Long id;
    public String studentName;
    public BigDecimal amountRequested;
    public BigDecimal fundedAmount;
    public String purpose;
    public LocalDate deadline;
    public RequestStatus status;
}
