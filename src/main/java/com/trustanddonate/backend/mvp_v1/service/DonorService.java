package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.DonorDashboardResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.DonorTransactionResponse;
import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.StudentProfile;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonorService {

    private final DonationRepository donationRepo;
    private final StudentProfileRepository profileRepo;
    private final StudentRequestRepository requestRepo;
    private final FileStorageService fileStorageService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public DonorService(DonationRepository donationRepo, StudentProfileRepository profileRepo, StudentRequestRepository requestRepo, FileStorageService fileStorageService) {
        this.donationRepo = donationRepo;
        this.profileRepo = profileRepo;
        this.requestRepo = requestRepo;
        this.fileStorageService = fileStorageService;
    }

    /**
     * 💸 DONOR DATA: Get "My Impact" & Transaction Data
     */
    public DonorDashboardResponse getDonorImpactData(User donor) {
        // 1. Activity: Total Amount & Students Supported
        BigDecimal totalDonated = donationRepo.sumTotalDonatedByDonor(donor);
        long studentsSupported = donationRepo.countStudentsSupportedByDonor(donor);

        // 2. Transaction Data: Detailed History
        List<Donation> rawDonations = donationRepo.findByDonor(donor);
        List<DonorTransactionResponse> history = rawDonations.stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());

        return new DonorDashboardResponse(
                donor.getName(),
                donor.isVerifiedDonor(), // Needs User entity update or SchemaFixer handling
                totalDonated,
                studentsSupported,
                history
        );
    }

    private DonorTransactionResponse mapToTransactionResponse(Donation d) {
        String studentDisplayName = "Student";
        
        // Privacy: Format name as "Arun K."
        if (d.getRequest() != null && d.getRequest().getStudent() != null) {
            StudentProfile profile = profileRepo.findByUserId(d.getRequest().getStudent().getId()).orElse(null);
            if (profile != null && profile.getFullName() != null) {
                String[] parts = profile.getFullName().trim().split("\\s+");
                if (parts.length > 1) {
                    studentDisplayName = parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
                } else {
                    studentDisplayName = parts[0];
                }
            }
        }

        return new DonorTransactionResponse(
                d.getTransactionId(),
                studentDisplayName,
                d.getRequest() != null ? d.getRequest().getCollegeName() : "Unknown",
                d.getAmount(),
                d.getDonatedAt(), 
                d.isVerified() ? "VERIFIED" : "PENDING",
                d.getPaymentScreenshotPath() != null ? baseUrl + "/files/" + d.getPaymentScreenshotPath() : null
        );
    }

    // 🔍 SEARCH FOR DONORS
    public Page<StudentRequest> searchRequests(
            String search,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable
    ) {
        return requestRepo.searchForDonor(
                RequestStatus.VERIFIED, // Only VERIFIED requests are public
                (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null,
                minAmount,
                maxAmount,
                pageable
        );
    }

    // 📄 GET SINGLE VERIFIED REQUEST
    public StudentRequest getVerifiedRequestById(Long id) {
        return requestRepo.findByIdAndStatus(id, RequestStatus.VERIFIED)
                .orElseThrow(() -> new RuntimeException("Request not found or not verified"));
    }

    // 💰 FUND (Internal Tracking / Pledge)
    @Transactional
    public StudentRequest fund(User donor, Long requestId, BigDecimal amount, String idempotencyKey) {
        StudentRequest req = getVerifiedRequestById(requestId);

        // In a real flow, we would check idempotency key here.

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donation.setTransactionId(idempotencyKey); // Using idempotency key as placeholder txn id
        donation.setVerified(false); // Pending manual verification or payment gateway callback
        
        donationRepo.save(donation);

        return req;
    }

    // 📸 SUBMIT DONATION PROOF (Authenticated)
    @Transactional
    public void submitDonationProof(Long requestId, BigDecimal amount, String transactionId, MultipartFile proof, User donor) throws Exception {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Donation amount must be positive");
        }

        String proofPath = fileStorageService.saveFile(proof);

        Donation donation = new Donation();
        donation.setRequest(req);
        donation.setDonor(donor); // ✅ Link to authenticated donor
        donation.setAmount(amount);
        donation.setTransactionId(transactionId);
        donation.setPaymentScreenshotPath(proofPath);
        donation.setVerified(false);

        donationRepo.save(donation);
    }
}