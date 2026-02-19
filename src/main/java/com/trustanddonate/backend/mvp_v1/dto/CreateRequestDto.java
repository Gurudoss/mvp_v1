package com.trustanddonate.backend.mvp_v1.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateRequestDto {

    private BigDecimal amountRequested;
    private String purpose;
    private LocalDate deadline;

    public BigDecimal getAmountRequested() {
        return amountRequested;
    }

    public void setAmountRequested(BigDecimal amountRequested) {
        this.amountRequested = amountRequested;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
