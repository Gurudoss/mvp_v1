package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.DonorDashboardResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.DonorTransactionResponse;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonorService {

    private final DonationRepository donationRepo;
    private final StudentProfileRepository profileRepo;
    private final StudentRequestRepository requestRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public DonorService(
            DonationRepository donationRepo,
            StudentProfileRepository profileRepo,
            StudentRequestRepository requestRepo,
            FileStorageService fileStorageService,
            RequestTrackingService trackingService
    ) {
        this.donationRepo = donationRepo;
        this.profileRepo = profileRepo;
        this.requestRepo = requestRepo;
        this.fileStorageService = fileStorageService;
        this.trackingService = trackingService;
    }

    //  DONOR IMPACT DASHBOARD
    public DonorDashboardResponse getDonorImpactData(User donor) {
        BigDecimal totalDonated = donationRepo.sumTotalDonatedByDonor(donor);
        long studentsSupported = donationRepo.countStudentsSupportedByDonor(donor);

        List<DonorTransactionResponse> history = donationRepo.findByDonor(donor)
                .stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());

        return new DonorDashboardResponse(
                donor.getName(),
                donor.isVerifiedDonor(),
                totalDonated,
                studentsSupported,
                history
        );
    }

    //  SEARCH VERIFIED REQUESTS — donor dashboard list
    public Page<StudentRequest> searchRequests(
            String search,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable
    ) {
        return requestRepo.searchForDonor(
                RequestStatus.VERIFIED,
                (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null,
                minAmount,
                maxAmount,
                pageable
        );
    }

    //  FIX: donor detail page shows FUNDED, PAYMENT_CONFIRMED, COMPLETED too
    // Previous code only fetched VERIFIED — donor can't see completion proof or funded state
    @Transactional(readOnly = true)
    public StudentRequest getVerifiedRequestById(Long id) {
        //  FIX: Use JOIN FETCH to load documents eagerly
        StudentRequest req = requestRepo.findByIdWithDocuments(id)
                .filter(r ->
                        r.getStatus() == RequestStatus.VERIFIED ||
                        r.getStatus() == RequestStatus.FUNDED ||
                                r.getStatus() == RequestStatus.PAYMENT_CONFIRMED ||
                        r.getStatus() == RequestStatus.COMPLETED
                )
                .orElseThrow(() -> new RuntimeException("Request not found or not accessible"));

        return req;
    }

    //  FUND REQUEST (pledge/tracking)
    @Transactional
    public StudentRequest fund(User donor, Long requestId, BigDecimal amount, String idempotencyKey) {
        StudentRequest req = getVerifiedRequestById(requestId);

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donation.setTransactionId(idempotencyKey);
        donation.setVerified(false);
        donationRepo.save(donation);

        return req;
    }

    // ✅ UPLOAD PAYMENT PROOF
    @Transactional
    public void submitDonationProof(
            Long requestId,
            BigDecimal amount,
            String transactionId,
            MultipartFile proof,
            User donor
    ) throws Exception {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getFundedAmount().compareTo(req.getAmountRequested()) >= 0) {
        throw new RuntimeException("Request already fully funded");
    }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Donation amount must be positive");
        }

        String proofPath = fileStorageService.saveFile(proof);

        Donation donation = new Donation();
        donation.setRequest(req);
        donation.setDonor(donor);
        donation.setAmount(amount);
        donation.setTransactionId(transactionId);
        donation.setPaymentScreenshotPath(proofPath);
        donation.setVerified(false);
        donationRepo.save(donation);

        trackingService.track(req, req.getStatus(), "DONOR", "Payment proof submitted by donor");
    }

    // ── PRIVATE HELPER ──────────────────────────────────────────────────────
    private DonorTransactionResponse mapToTransactionResponse(Donation d) {
        String studentDisplayName = "Student";

        if (d.getRequest() != null && d.getRequest().getStudent() != null) {
            StudentProfile profile = profileRepo.findByUserId(
                    d.getRequest().getStudent().getId()).orElse(null);
            if (profile != null && profile.getFullName() != null) {
                String[] parts = profile.getFullName().trim().split("\\s+");
                studentDisplayName = parts.length > 1
                        ? parts[0] + " " + parts[parts.length - 1].charAt(0) + "."
                        : parts[0];
            }
        }

        return new DonorTransactionResponse(
                d.getTransactionId(),
                studentDisplayName,
                d.getRequest() != null ? d.getRequest().getCollegeName() : "Unknown",
                d.getAmount(),
                d.getDonatedAt(),
                d.isVerified() ? "VERIFIED" : "PENDING",
                d.getPaymentScreenshotPath() != null
                        ? baseUrl + "/files/" + d.getPaymentScreenshotPath()
                        : null
        );
    }
}