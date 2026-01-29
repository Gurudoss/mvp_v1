package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.DonorRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminRequestResponse;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StudentRequestMapper {

    // ================= STUDENT =================
    public static StudentRequestResponse toStudent(StudentRequest req) {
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

    // ================= DONOR =================
    public static DonorRequestResponse toDonor(StudentRequest req) {
        DonorRequestResponse dto = new DonorRequestResponse();
        dto.id = req.getId();
        dto.studentName = req.getStudent().getName();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.urgency = calculateUrgency(req.getDeadline());
        dto.status = req.getStatus();
        return dto;
    }

    // ================= ADMIN =================
    public static AdminRequestResponse toAdmin(StudentRequest req) {
        AdminRequestResponse dto = new AdminRequestResponse();
        dto.id = req.getId();
        dto.studentName = req.getStudent().getName();
        dto.studentEmail = req.getStudent().getEmail();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.deadline = req.getDeadline();
        dto.status = req.getStatus();
        dto.requestCreatedAt = req.getCreatedAt();
        return dto;
    }

    // ================= URGENCY LOGIC =================
    private static String calculateUrgency(LocalDate deadline) {
        if (deadline == null) return "LOW";

        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), deadline);

        if (daysLeft <= 7) return "HIGH";
        if (daysLeft <= 21) return "MEDIUM";
        return "LOW";
    }
}
