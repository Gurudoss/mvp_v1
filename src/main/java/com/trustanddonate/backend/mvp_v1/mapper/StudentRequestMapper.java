package com.trustanddonate.backend.mvp_v1.mapper;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.DonorRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminRequestResponse;


public class StudentRequestMapper {

    // STUDENT VIEW
    public static StudentRequestResponse toStudent(StudentRequest req) {
        StudentRequestResponse dto = new StudentRequestResponse();
        dto.id = req.getId();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.status = req.getStatus();
        dto.deadline = req.getDeadline();
        dto.createdAt=req.getCreatedAt();
        return dto;
    }

    // DONOR VIEW
    public static DonorRequestResponse toDonor(StudentRequest req) {
        DonorRequestResponse dto = new DonorRequestResponse();
        dto.id = req.getId();
        dto.studentName = req.getStudent().getName();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.deadline = req.getDeadline();
        dto.status = req.getStatus();
        return dto;
    }

    // ADMIN VIEW
    public static AdminRequestResponse toAdmin(StudentRequest req) {
        AdminRequestResponse dto = new AdminRequestResponse();
        dto.id = req.getId();
        dto.studentName = req.getStudent().getName();
        dto.studentEmail = req.getStudent().getEmail();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.status = req.getStatus();
        dto.deadline = req.getDeadline();
        dto.requestCreatedAt = req.getCreatedAt();
        return dto;
    }
}
