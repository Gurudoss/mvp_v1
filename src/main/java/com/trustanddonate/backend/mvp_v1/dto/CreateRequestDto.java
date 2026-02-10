package com.trustanddonate.backend.mvp_v1.dto;

import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;

public class CreateRequestDto {

    
    @NotNull(message = "Amount requested is required")
    public BigDecimal amountRequested;

    public String purpose;
    @NotNull(message = "Deadline is required")
    public LocalDate getDeadline() {
    return deadline;
}

public void setDeadline(LocalDate deadline) {
    this.deadline = deadline;
}
    public LocalDate deadline;
}
