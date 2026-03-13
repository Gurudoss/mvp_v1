package com.trustanddonate.backend.mvp_v1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class DonateRequestDto {

    @NotNull
    @Positive
    public BigDecimal amount;
}
