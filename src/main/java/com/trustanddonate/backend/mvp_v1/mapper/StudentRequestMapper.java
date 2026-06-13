package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.dto.response.*;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

public class StudentRequestMapper {

    // ───────── HELPERS ─────────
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

    // ===========================
    // STUDENT LIST (NO PAYMENT)
    // ===========================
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

        dto.setDocuments(List.of());
        dto.setCompletionDocs(List.of());

        return dto;
    }

    // ===========================
    // STUDENT DETAIL (NO PAYMENT)
    // ===========================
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

        dto.setParentName(req.getGuardianName());
        dto.setParentPhoneNumber(req.getGuardianPhoneNumber());
        dto.setStudentIdNumber(req.getStudentIdNumber());

        dto.setDocuments(mapDocuments(safeDocs(req)));
        dto.setPaymentConfirmationMessage(
    req.getPaymentConfirmationMessage()
);

if (req.getPaymentConfirmationFile() != null) {

    dto.setPaymentConfirmationFile(
        "/files/secure/" +
        req.getPaymentConfirmationFile()
    );
}
dto.setCompletionMessage(
    req.getCompletionMessage()
);

dto.setCompletedBy(
    req.getCompletedBy()
);

dto.setCompletionDocs(
    mapDocuments(
        safeDocs(req).stream()
            .filter(d ->
                d.getDocType() ==
                RequestDocumentType.COMPLETION_PROOF
            )
            .toList()
    )
);

        return dto;
    }

    // ===========================
    // DONOR LIST (WITH PAYMENT)
    // ===========================
    public static DonorRequestResponse toDonorList(StudentRequest req) {
        DonorRequestResponse dto = new DonorRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);

        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());
        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());

        // 🔥 PAYMENT
        dto.setPaymentType(req.getPaymentType());
        dto.setUpiId(req.getUpiId());
        dto.setAccountName(req.getAccountName());
        dto.setAccountNumber(req.getAccountNumber());
        dto.setBankName(req.getBankName());
        dto.setIfsc(req.getIfsc());
        dto.setPaymentLink(req.getPaymentLink());

        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : null);
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);

        dto.setCompletionDocs(List.of());

        return dto;
    }

    // ===========================
    // DONOR DETAIL (WITH PAYMENT)
    // ===========================
    public static DonorRequestResponse toDonor(StudentRequest req) {
        DonorRequestResponse dto = new DonorRequestResponse();

        dto.setId(req.getId());
        dto.setStudentName(req.getStudent() != null ? req.getStudent().getName() : null);
        dto.setStudentEmail(req.getStudent() != null ? req.getStudent().getEmail() : null);

        dto.setAmount(req.getAmountRequested());
        dto.setFundedAmount(req.getFundedAmount() != null ? req.getFundedAmount() : BigDecimal.ZERO);
        dto.setPurpose(req.getPurpose());

        dto.setCollegeName(req.getCollegeName());
        dto.setCourse(req.getCourse());

        // 🔥 PAYMENT
        dto.setPaymentType(req.getPaymentType());
        dto.setUpiId(req.getUpiId());
        dto.setAccountName(req.getAccountName());
        dto.setAccountNumber(req.getAccountNumber());
        dto.setBankName(req.getBankName());
        dto.setIfsc(req.getIfsc());
        dto.setPaymentLink(req.getPaymentLink());

        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : null);
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);

        

Donation donation = null;

if (req.getDonations() != null &&
    !req.getDonations().isEmpty()) {

    donation =
        req.getDonations()
           .iterator()
           .next();
}

if (donation != null) {

    dto.setPaymentRejected(
        donation.isPaymentRejected()
    );

    dto.setPaymentRejectionReason(
        donation.getPaymentRejectionReason()
    );
}

        dto.setCompletionDocs(mapDocuments(
                safeDocs(req).stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.COMPLETION_PROOF)
                        .toList()
        ));
        boolean donorHasDonation =
        req.getDonations() != null &&
        !req.getDonations().isEmpty();
        dto.setHasDonated(
    donorHasDonation
);

boolean pending =
        donorHasDonation &&
        req.getDonations().stream()
                .anyMatch(d -> !d.isVerified());

dto.setPaymentPending(pending);

if (donorHasDonation) {

    dto.setPaymentConfirmationMessage(
            req.getPaymentConfirmationMessage()
    );

    if (req.getPaymentConfirmationFile() != null) {
        dto.setPaymentConfirmationFile(
                "/files/secure/" +
                req.getPaymentConfirmationFile()
        );
    }

    dto.setCompletionMessage(
            req.getCompletionMessage()
    );

    dto.setCompletedBy(
            req.getCompletedBy()
    );

    dto.setCompletionDocs(
            mapDocuments(
                    safeDocs(req).stream()
                            .filter(d ->
                                    d.getDocType() ==
                                    RequestDocumentType.COMPLETION_PROOF
                            )
                            .toList()
            )
    );

} else {

    dto.setPaymentConfirmationMessage(null);
    dto.setPaymentConfirmationFile(null);
    dto.setCompletionMessage(null);
    dto.setCompletedBy(null);
    dto.setCompletionDocs(List.of());
}

        return dto;
    }

    // ===========================
    // ADMIN LIST (WITH PAYMENT)
    // ===========================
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

        // 🔥 PAYMENT
        dto.setPaymentType(req.getPaymentType());
        dto.setUpiId(req.getUpiId());
        dto.setAccountName(req.getAccountName());
        dto.setAccountNumber(req.getAccountNumber());
        dto.setBankName(req.getBankName());
        dto.setIfsc(req.getIfsc());
        dto.setPaymentLink(req.getPaymentLink());

        dto.setDeadline(req.getDeadline() != null ? req.getDeadline().toString() : null);
        dto.setCreatedAt(req.getCreatedAt() != null ? req.getCreatedAt().toString() : null);
        dto.setStatus(req.getStatus() != null ? req.getStatus().name() : "CREATED");
        dto.setUrgency(req.getDeadline() != null ? UrgencyCalculator.calculate(req.getDeadline()).name() : null);

        dto.setDocuments(List.of());
        dto.setPendingPayments(List.of());
        dto.setCompletionDocs(List.of());

        return dto;
    }

    // ===========================
    // ADMIN DETAIL (WITH PAYMENT)
    // ===========================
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

        // 🔥 PAYMENT
        dto.setPaymentType(req.getPaymentType());
        dto.setUpiId(req.getUpiId());
        dto.setAccountName(req.getAccountName());
        dto.setAccountNumber(req.getAccountNumber());
        dto.setBankName(req.getBankName());
        dto.setIfsc(req.getIfsc());
        dto.setPaymentLink(req.getPaymentLink());

        dto.setDocuments(mapDocuments(safeDocs(req)));
        dto.setPaymentConfirmationMessage(
    req.getPaymentConfirmationMessage()
);

if (
    req.getPaymentConfirmationFile()
        != null
) {

    dto.setPaymentConfirmationFile(
        "/files/secure/" +
        req.getPaymentConfirmationFile()
    );
}
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        if (req.getDonations() != null) {
           dto.setPendingPayments(
    req.getDonations()
       .stream()
       .filter(d ->
           !d.isVerified()
           && !d.isPaymentRejected()
       )
       .map(d ->
           DonationMapper.toAdminDonationResponse(
               d,
               baseUrl
           ))
       .toList()
);
        } else {
            dto.setPendingPayments(List.of());
        }

        dto.setCompletionMessage(
    req.getCompletionMessage()
);

dto.setCompletedBy(
    req.getCompletedBy()
);

dto.setCompletionDocs(
    mapDocuments(
        safeDocs(req).stream()
            .filter(d ->
                d.getDocType() ==
                RequestDocumentType.COMPLETION_PROOF
            )
            .toList()
    )
);

// Student Profile data
StudentProfile profile =
        req.getStudent().getStudentProfile();

if (profile != null) {

    dto.setPhoneNumber(
            profile.getPhoneNumber()
    );

    dto.setStudentCity(
            profile.getCity()
    );

    dto.setStudentState(
            profile.getState()
    );

    dto.setYear(
            profile.getYearOfStudy()
    );
}

// Parent data
dto.setParentName(
        req.getGuardianName()
);

dto.setParentPhone(
        req.getGuardianPhoneNumber()
);

// Student ID
dto.setStudentIdNumber(
        req.getStudentIdNumber()
);

        return dto;
    }
}