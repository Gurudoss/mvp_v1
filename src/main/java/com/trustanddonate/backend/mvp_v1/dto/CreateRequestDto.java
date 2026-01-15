package com.trustanddonate.backend.mvp_v1.dto;

import java.time.LocalDate;

public class CreateRequestDto {
    public Double amountRequested;
    public String purpose;
    public LocalDate deadline;
}
