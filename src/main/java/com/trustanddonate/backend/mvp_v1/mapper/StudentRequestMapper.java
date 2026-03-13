package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.DonorRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.AdminRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.RequestDocumentResponse;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;

<<<<<<< HEAD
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
=======
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StudentRequestMapper {

    // ================= STUDENT =================
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    public static StudentRequestResponse toStudent(StudentRequest req) {

        StudentRequestResponse dto = new StudentRequestResponse();
<<<<<<< HEAD

        dto.setId(req.getId());
        dto.setAmountRequested(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount());
        dto.setPurpose(req.getPurpose());
        dto.setStatus(req.getStatus());
        dto.setDeadline(req.getDeadline());
        dto.setCreatedAt(req.getCreatedAt());
        dto.setUrgency(UrgencyCalculator.calculate(req.getDeadline()));

        // documents for student
        dto.setDocuments(mapDocuments(req.getDocuments()));
        dto.setRejectionReason(req.getRejectionReason());


        return dto;
    }

    // ================= DONOR VIEW =================
=======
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
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    public static DonorRequestResponse toDonor(StudentRequest req) {

        DonorRequestResponse dto = new DonorRequestResponse();
<<<<<<< HEAD

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent().getName());
        dto.setAmountRequested(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount());
        dto.setPurpose(req.getPurpose());
        dto.setDeadline(req.getDeadline());
        dto.setStatus(req.getStatus());
        dto.setUrgency(UrgencyCalculator.calculate(req.getDeadline()));

        // documents for donor
      

        return dto;
    }

    // ================= ADMIN VIEW =================
=======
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
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    public static AdminRequestResponse toAdmin(StudentRequest req) {

        AdminRequestResponse dto = new AdminRequestResponse();
<<<<<<< HEAD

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

        // documents for admin
        dto.setDocuments(mapDocuments(req.getDocuments()));
        dto.setRejectionReason(req.getRejectionReason());


=======
        dto.id = req.getId();
        dto.studentName = req.getStudent().getName();
        dto.studentEmail = req.getStudent().getEmail();
        dto.amountRequested = req.getAmountRequested();
        dto.fundedAmount = req.getFundedAmount();
        dto.purpose = req.getPurpose();
        dto.deadline = req.getDeadline();
        dto.status = req.getStatus();
        dto.requestCreatedAt = req.getCreatedAt();
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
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
