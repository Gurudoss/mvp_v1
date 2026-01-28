package com.trustanddonate.backend.mvp_v1.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateRequestDto {

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    public BigDecimal amountRequested;

    @NotBlank(message = "Purpose is required")
    @Size(max = 1000, message = "Purpose too long")
    public String purpose;

    @NotNull(message = "Deadline is required")
    @Future(message = "Deadline must be in the future")
    public LocalDate deadline;
}
