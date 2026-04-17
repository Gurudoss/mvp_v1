package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.dto.response.*;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

public class StudentRequestMapper {

    // ── SHARED HELPER ────────────────────────────────────────────────────────
    private static List<RequestDocumentResponse> mapDocuments(List<RequestDocument> docs) {
        if (docs == null || docs.isEmpty()) return List.of();
        return docs.stream()
                .map(d -> new RequestDocumentResponse(
                        d.getId(),
                        d.getFileName(),
                        "/files/" + d.getFilePath()
                ))
                .toList();
    }

    private static List<RequestDocument> safeDocs(StudentRequest req) {
        return req.getDocuments() != null 
        ? new ArrayList<>(req.getDocuments()) 
        : List.of();
    }

    // ════════════════════════════════════════════════════════════════════════
    // STUDENT LIST — used by GET /student/request (dashboard list)
    //  NEVER touches documents/donations — avoids LazyInitializationException
    // ════════════════════════════════════════════════════════════════════════
    public static StudentRequestResponse toStudentList(StudentRequest req) {
        StudentRequestResponse dto = new StudentRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);
        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());
        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setCreatedAt(req.getCreatedAt() != null ? req.getCreatedAt().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : "CREATED");
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);
        dto.setRejectionReason(req.getRejectionReason());

        //  Empty lists — do NOT call req.getDocuments() here
        dto.setDocuments(List.of());
        dto.setCompletionDocs(List.of());

        return dto;
    }

    // ════════════════════════════════════════════════════════════════════════
    // STUDENT DETAIL — used by GET /student/request/{id} (detail view)
    // Safe: findByIdAndStudentWithDocuments uses JOIN FETCH
    // ════════════════════════════════════════════════════════════════════════
    public static StudentRequestResponse toStudent(StudentRequest req) {
        StudentRequestResponse dto = new StudentRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);
        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : "CREATED");
        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setCreatedAt(req.getCreatedAt() != null ? req.getCreatedAt().toString() : null);
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());
        dto.setFamilyBackground(req.getFamilyBackground());
        dto.setConsequence(req.getConsequence());
        dto.setCollegePaymentDetails(req.getCollegePaymentDetails());
        dto.setParentName(req.getGuardianName());
        dto.setParentPhone(req.getGuardianPhoneNumber());
        dto.setStudentIdNumber(req.getStudentIdNumber());
        dto.setRejectionReason(req.getRejectionReason());
        dto.setCompletionMessage(req.getCompletionMessage());
        dto.setCompletedBy(req.getCompletedBy());
        

        // Safe — detail endpoint uses JOIN FETCH
        dto.setDocuments(mapDocuments(
                safeDocs(req).stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.APPLICATION_DOC)
                        .toList()
        ));
        dto.setCompletionDocs(mapDocuments(
                safeDocs(req).stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.COMPLETION_PROOF)
                        .toList()
        ));

        return dto;
    }

    // ════════════════════════════════════════════════════════════════════════
    // DONOR LIST — used by GET /donor/requests (dashboard cards)
    //  NEVER touches documents — avoids LazyInitializationException
    // ════════════════════════════════════════════════════════════════════════
    public static DonorRequestResponse toDonorList(StudentRequest req) {
        DonorRequestResponse dto = new DonorRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);
        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setFamilyBackground(req.getFamilyBackground());
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());
        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : null);
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);
       

        //  Empty — do NOT call req.getDocuments() here
        dto.setCompletionDocs(List.of());

        return dto;
    }

    // ════════════════════════════════════════════════════════════════════════
    // DONOR DETAIL — used by GET /donor/request/{id}
    // Safe: getVerifiedRequestById uses findById (single entity, session open)
    // ════════════════════════════════════════════════════════════════════════
    public static DonorRequestResponse toDonor(StudentRequest req) {
        DonorRequestResponse dto = new DonorRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);
        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setFamilyBackground(req.getFamilyBackground());
        dto.setConsequence(req.getConsequence());
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());
        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : null);
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);
        dto.setCollegeVerified(req.isCollegeVerified());
        dto.setCollegePaymentDetails(req.isCollegeVerified() ? req.getCollegePaymentDetails() : null);
        dto.setCompletionMessage(req.getCompletionMessage());
        dto.setCompletedBy(req.getCompletedBy());
       

        // Safe for detail — session still open
        dto.setCompletionDocs(mapDocuments(
                safeDocs(req).stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.COMPLETION_PROOF)
                        .toList()
        ));

        return dto;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ADMIN LIST — used by GET /admin/requests (dashboard table)
    //  NEVER touches documents/donations — avoids LazyInitializationException
    // ════════════════════════════════════════════════════════════════════════
    public static AdminRequestResponse toAdminList(StudentRequest req) {
        AdminRequestResponse dto = new AdminRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);
        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());
        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setCreatedAt(req.getCreatedAt() != null ? req.getCreatedAt().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : "CREATED");
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);
        dto.setRejectionReason(req.getRejectionReason());
        dto.setParentName(req.getGuardianName());
        dto.setParentPhone(req.getGuardianPhoneNumber());
        dto.setAge(req.getAge());
dto.setPhoneNumber(req.getPhoneNumber());

dto.setCollegeWebsite(req.getCollegeWebsite());
dto.setCollegeContactNumber(req.getCollegeContactNumber());
dto.setCollegePaymentType(req.getCollegePaymentType());dto.setAge(req.getAge());
dto.setPhoneNumber(req.getPhoneNumber());

dto.setCollegeWebsite(req.getCollegeWebsite());
dto.setCollegeContactNumber(req.getCollegeContactNumber());
dto.setCollegePaymentType(req.getCollegePaymentType());
dto.setCollegeBankName(req.getCollegeBankName());
dto.setCollegeAccountNumber(req.getCollegeAccountNumber());
dto.setCollegeIfsc(req.getCollegeIfsc());
dto.setCollegeUpiId(req.getCollegeUpiId());
dto.setCollegePaymentLink(req.getCollegePaymentLink());
dto.setCollegeNoticePath(req.getCollegeNoticePath());

        

        //  Empty — do NOT call req.getDocuments() or req.getDonations() here
        dto.setDocuments(List.of());
        dto.setPendingPayments(List.of());
        dto.setCompletionDocs(List.of());

        return dto;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ADMIN DETAIL — used by GET /admin/request/{id}
    // Safe: adminService.getRequestById uses findById (single entity)
    // ════════════════════════════════════════════════════════════════════════
    public static AdminRequestResponse toAdmin(StudentRequest req) {
        AdminRequestResponse dto = new AdminRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);
        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : "CREATED");
        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setCreatedAt(req.getCreatedAt() != null ? req.getCreatedAt().toString() : null);
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());
        dto.setStudentIdNumber(req.getStudentIdNumber());
        dto.setParentName(req.getGuardianName());
        dto.setParentPhone(req.getGuardianPhoneNumber());
        dto.setFamilyBackground(req.getFamilyBackground());
        dto.setConsequence(req.getConsequence());
        dto.setCollegePaymentDetails(req.getCollegePaymentDetails());
        dto.setRejectionReason(req.getRejectionReason());
        dto.setCompletionMessage(req.getCompletionMessage());
        dto.setCompletedBy(req.getCompletedBy());
        

        // Safe for detail — session still open
        dto.setDocuments(mapDocuments(
                safeDocs(req).stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.APPLICATION_DOC)
                        .toList()
        ));
        dto.setCompletionDocs(mapDocuments(
                safeDocs(req).stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.COMPLETION_PROOF)
                        .toList()
        ));

        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        if (req.getDonations() != null) {
            dto.setPendingPayments(
                    req.getDonations().stream()
                            .filter(d -> !d.isVerified())
                            .map(d -> DonationMapper.toAdminDonationResponse(d, baseUrl))
                            .toList()
            );
        } else {
            dto.setPendingPayments(List.of());
        }

        return dto;
    }
}