package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.PublicRequestResponse;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublicService {

    private final StudentRequestRepository requestRepo;
    private final StudentProfileRepository profileRepo;
    private final DonationRepository donationRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public PublicService(
            StudentRequestRepository requestRepo,
            StudentProfileRepository profileRepo,
            DonationRepository donationRepo,
            FileStorageService fileStorageService,
            RequestTrackingService trackingService
    ) {
        this.requestRepo = requestRepo;
        this.profileRepo = profileRepo;
        this.donationRepo = donationRepo;
        this.fileStorageService = fileStorageService;
        this.trackingService = trackingService;
    }

    // ✅ FIX: takes plain Long id — frontend sends /public/request/5 not REQ-XXX
    public PublicRequestResponse getPublicRequest(Long id) {
        StudentRequest request = requestRepo.findById(id)
                .filter(r ->
                        r.getStatus() == RequestStatus.VERIFIED ||
                        r.getStatus() == RequestStatus.FUNDED ||
                        r.getStatus() == RequestStatus.PAYMENT_CONFIRMED ||
                        r.getStatus() == RequestStatus.COMPLETED ||
                        r.getStatus() == RequestStatus.EXPIRED
                )
                .orElseThrow(() -> new RuntimeException("Request not found or not available"));

        String dynamicBaseUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath().build().toUriString();

        StudentProfile profile = profileRepo.findByUserId(request.getStudent().getId())
                .orElse(null);

        PublicRequestResponse response = new PublicRequestResponse();

        response.setId(request.getId());

        // Student display name — privacy: "Arun K."
        String displayName = "Student";
        if (profile != null && profile.getFullName() != null) {
            String[] parts = profile.getFullName().trim().split("\\s+");
            displayName = parts.length > 1
                    ? parts[0] + " " + parts[parts.length - 1].charAt(0) + "."
                    : parts[0];
        }
        response.setStudentName(displayName);

        response.setCollegeName(request.getCollegeName());
        response.setCourse(request.getCourse());
        response.setPurpose(request.getPurpose());
        response.setAmount(request.getAmountRequested());
        response.setFundedAmount(
                request.getFundedAmount() != null ? request.getFundedAmount() : BigDecimal.ZERO);
        response.setDeadline(request.getDeadline() != null ? request.getDeadline().toString() : null);
        response.setStatus(request.getStatus().name());
        response.setUrgency(request.getUrgency() != null ? request.getUrgency().name() : null);

        // ✅ FIX: verifications{} object — matches PublicRequest.tsx VerificationBadges component
        PublicRequestResponse.Verifications v = new PublicRequestResponse.Verifications();
        v.setCollegeConfirmed(request.isCollegeConfirmed());
        v.setFeeLetterVerified(request.isFeeDemandLetterVerified());
        v.setIdentityChecked(request.isIdentityChecked());
        v.setGuardianContacted(request.isGuardianContacted());
        response.setVerifications(v);

        // ✅ FIX: completionUpdate{} — matches PublicRequest.tsx completionUpdate block
        if (request.getStatus() == RequestStatus.COMPLETED
                && request.getCompletionMessage() != null) {

            PublicRequestResponse.CompletionUpdate cu = new PublicRequestResponse.CompletionUpdate();
            cu.setMessage(request.getCompletionMessage());

            // Collect all COMPLETION_PROOF docs
            if (request.getDocuments() != null) {
                List<PublicRequestResponse.CompletionDoc> docs = request.getDocuments()
                        .stream()
                        .filter(d -> d.getDocType() == RequestDocumentType.COMPLETION_PROOF)
                        .map(d -> {
                            PublicRequestResponse.CompletionDoc doc =
                                    new PublicRequestResponse.CompletionDoc();
                            doc.setId(d.getId());
                            doc.setUrl(dynamicBaseUrl + "/files/" + d.getFilePath());
                            doc.setName(d.getFileName());
                            return doc;
                        })
                        .collect(Collectors.toList());
                cu.setDocuments(docs);
            }

            response.setCompletionUpdate(cu);
        }

        return response;
    }

    // ✅ ANONYMOUS DONATION — public page donate flow
    public void submitDonation(
            Long requestId, BigDecimal amount, MultipartFile screenshot,
            String donorName, String donorEmail
    ) throws Exception {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Donation amount must be positive");
        }

        RequestStateGuard.ensureCanFund(req.getStatus());

        String screenshotPath = fileStorageService.saveFile(screenshot);

        Donation donation = new Donation();
        donation.setRequest(req);
        donation.setAmount(amount);
        donation.setPaymentScreenshotPath(screenshotPath);
        donation.setAnonymousDonorName(donorName);
        donation.setAnonymousDonorEmail(donorEmail);
        donation.setVerified(false);
        donationRepo.save(donation);
    }

    // ✅ KEPT for backward compat — PublicController no longer calls this
    // but kept in case any internal code still uses it
    public long parseRequestId(String requestIdString) {
        try {
            return Long.parseLong(requestIdString);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid request ID: " + requestIdString);
        }
    }
}