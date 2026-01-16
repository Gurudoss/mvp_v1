package com.trustanddonate.backend.mvp_v1.dto;

import java.time.LocalDate;
import java.math.BigDecimal;

public class CreateRequestDto {
    public BigDecimal amountRequested;
    public String purpose;
    public LocalDate deadline;
}
