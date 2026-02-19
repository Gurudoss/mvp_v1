package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.DonorRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.RequestDocumentResponse;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;

import java.util.List;

public class StudentRequestMapper {

    // ===== DOCUMENT MAPPING =====
    private static List<RequestDocumentResponse> mapDocuments(List<RequestDocument> docs) {
        return docs.stream()
                .map(d -> new RequestDocumentResponse(
                        d.getId(),
                        d.getFileName(),
                        "/files/" + d.getFilePath()
                ))
                .toList();
    }

    // ================= STUDENT VIEW =================
    public static StudentRequestResponse toStudent(StudentRequest req) {

        StudentRequestResponse dto = new StudentRequestResponse();

        dto.setId(req.getId());
        dto.setAmountRequested(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount());
        dto.setPurpose(req.getPurpose());
        dto.setStatus(req.getStatus());
        dto.setDeadline(req.getDeadline());
        dto.setCreatedAt(req.getCreatedAt());
        dto.setUrgency(UrgencyCalculator.calculate(req.getDeadline()));

        // ⭐ documents for student
        dto.setDocuments(mapDocuments(req.getDocuments()));
        dto.setRejectionReason(req.getRejectionReason());


        return dto;
    }

    // ================= DONOR VIEW =================
    public static DonorRequestResponse toDonor(StudentRequest req) {

        DonorRequestResponse dto = new DonorRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent().getName());
        dto.setAmountRequested(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount());
        dto.setPurpose(req.getPurpose());
        dto.setDeadline(req.getDeadline());
        dto.setStatus(req.getStatus());
        dto.setUrgency(UrgencyCalculator.calculate(req.getDeadline()));

        // ⭐ documents for donor
      

        return dto;
    }

    // ================= ADMIN VIEW =================
    public static AdminRequestResponse toAdmin(StudentRequest req) {

        AdminRequestResponse dto = new AdminRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent().getName());
        dto.setStudentEmail(req.getStudent().getEmail());
        dto.setAmountRequested(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount());
        dto.setPurpose(req.getPurpose());
        dto.setStatus(req.getStatus());
        dto.setDeadline(req.getDeadline());
        dto.setRequestCreatedAt(req.getCreatedAt());
        dto.setUrgency(UrgencyCalculator.calculate(req.getDeadline()));

        // ⭐ documents for admin
        dto.setDocuments(mapDocuments(req.getDocuments()));
        dto.setRejectionReason(req.getRejectionReason());


        return dto;
    }
}
