package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;

public class StudentRequestMapper {

    public static StudentRequestResponse toResponse(StudentRequest req) {
        StudentRequestResponse dto = new StudentRequestResponse();
        dto.id = req.getId();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.status = req.getStatus();
        dto.deadline = req.getDeadline();
        dto.createdAt = req.getCreatedAt();
        return dto;
    }
}
