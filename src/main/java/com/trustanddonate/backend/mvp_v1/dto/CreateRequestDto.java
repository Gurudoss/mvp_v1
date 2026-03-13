package com.trustanddonate.backend.mvp_v1.dto;
<<<<<<< HEAD

=======
import jakarta.validation.constraints.*;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateRequestDto {

<<<<<<< HEAD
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
=======
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    public BigDecimal amountRequested;

    @NotBlank(message = "Purpose is required")
    @Size(max = 1000, message = "Purpose too long")
    public String purpose;

    @NotNull(message = "Deadline is required")
    @Future(message = "Deadline must be in the future")
    public LocalDate deadline;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
}
