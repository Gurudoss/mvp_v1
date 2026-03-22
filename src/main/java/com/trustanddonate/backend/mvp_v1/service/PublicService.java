package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.PublicRequestResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.RequestTrackingResponse;
import com.trustanddonate.backend.mvp_v1.dto.response.VerificationBadgeResponse;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PublicService {

    private final StudentRequestRepository requestRepo;
    private final StudentProfileRepository profileRepo;
    private final DonationRepository donationRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    // Security: Simple XOR key to obfuscate sequential database IDs
    private static final long ID_OBFUSCATION_KEY = 92837465L;
    private static final int RADIX = 36;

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

    /**
     * STEP 1 & 2: Gets a verified request for public viewing.
     */
    public PublicRequestResponse getPublicRequest(Long id) {
        // Only show VERIFIED or later-stage requests publicly
        StudentRequest request = requestRepo.findById(id)
                .filter(r -> r.getStatus() != RequestStatus.CREATED && r.getStatus() != RequestStatus.REJECTED) // Prevent leaking existence of unverified/rejected requests
                .orElseThrow(() -> new RuntimeException("Request not found"));

        StudentProfile profile = profileRepo.findByUserId(request.getStudent().getId())
                .orElseThrow(() -> new RuntimeException("Student profile not found for this request"));

        // Dynamically determine base URL (e.g., http://192.168.1.5:8080) so mobile devices can load images
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        PublicRequestResponse response = new PublicRequestResponse();

        // Format a user-friendly ID
        String obfuscatedId = Long.toString(request.getId() ^ ID_OBFUSCATION_KEY, RADIX).toUpperCase();
        response.setRequestIdString("REQ-" + obfuscatedId);

        // Basic Identity: Format name as "Arun K."
        String fullName = profile.getFullName();
        String displayName = fullName;
        if (fullName != null && !fullName.isBlank()) {
            String[] parts = fullName.trim().split("\\s+");
            if (parts.length > 1) {
                displayName = parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
            }
        }
        response.setStudentFirstName(displayName);

        // Now reading from Request, not Profile
        response.setCollegeName(request.getCollegeName());
        response.setCourse(request.getCourse());
        response.setYear(request.getYear());
        
        // Funding Info
        response.setTotalFees(request.getTotalFees());
        response.setDeadline(request.getDeadline());
        response.setAmountRequested(request.getAmountRequested());
        response.setFundedAmount(request.getFundedAmount());
        
        // Combine story elements for the public view to build emotional connection
        StringBuilder fullStory = new StringBuilder();
        fullStory.append(request.getPurpose());
        if (request.getFamilyBackground() != null) fullStory.append("\n\nFamily Background: ").append(request.getFamilyBackground());
        if (request.getConsequence() != null) fullStory.append("\n\nIf not funded: ").append(request.getConsequence());
        
        response.setPurpose(fullStory.toString());
        response.setStatus(request.getStatus().name());

        // STEP 2: Add verification badges
        VerificationBadgeResponse badges = new VerificationBadgeResponse();
        badges.setCollegeConfirmed(request.isCollegeConfirmed());
        badges.setFeeDemandLetterVerified(request.isFeeDemandLetterVerified());
        badges.setIdentityChecked(request.isIdentityChecked());
        badges.setGuardianContacted(request.isGuardianContacted());
        response.setBadges(badges);

        // STEP 3 (Trust): Add payment details and disclaimers
        response.setVerificationDisclaimer("Documents verified by platform admin. Fee demand confirmed with the institution.");
        
        // Enhance Payment Disclaimer with actual College Payment Method if available
        String paymentMethod = "Institution Bank Transfer";
        if (request.getCollegeUpiId() != null && !request.getCollegeUpiId().isBlank()) {
            paymentMethod = "Direct UPI to College (" + request.getCollegeUpiId() + ")";
        } else if (request.getCollegePaymentLink() != null && !request.getCollegePaymentLink().isBlank()) {
            paymentMethod = "Official College Payment Link";
        }
        
        response.setPaymentDisclaimer("👉 Pay directly to college: Payment goes to the institution via " + paymentMethod + ". Trust & Donate does not hold funds.");



        // STEP 4: Funding Confirmation & Transparency Timeline
        response.setTimeline(trackingService.getTracking(request));

        // STEP 5: Show completion proof to close the trust loop
        if (request.getStatus() == RequestStatus.COMPLETED) {
            response.setCompletionThankYouMessage(request.getCompletionThankYouMessage());
            if (request.getFeeReceiptPath() != null) {
                response.setCompletionFeeReceiptUrl(baseUrl + "/files/" + request.getFeeReceiptPath());
            }
        }

        // 🎓 Profile Photo (Optional but powerful)
        if (request.getProfilePhotoPath() != null) {
            response.setProfilePhotoUrl(baseUrl + "/files/" + request.getProfilePhotoPath());
        }

        return response;
    }

    /**
     * STEP 3: Handles anonymous donation with screenshot upload (Concierge MVP).
     */
    public void submitDonation(Long requestId, BigDecimal amount, MultipartFile screenshot, String donorName, String donorEmail) throws Exception {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Donation amount must be positive");
        }

        // Donors can only fund requests that are VERIFIED
        RequestStateGuard.ensureCanFund(req.getStatus());

        String screenshotPath = fileStorageService.saveFile(screenshot);

        Donation donation = new Donation();
        donation.setRequest(req);
        donation.setAmount(amount);
        donation.setPaymentScreenshotPath(screenshotPath);
        donation.setAnonymousDonorName(donorName);
        donation.setAnonymousDonorEmail(donorEmail);
        donation.setVerified(false); // Awaiting admin verification

        donationRepo.save(donation);

        // IMPORTANT: The funded amount is NOT updated here.
        // It will be updated in Step 4 when the admin verifies the payment.
    }

    public long parseRequestId(String requestIdString) {
        if (!requestIdString.startsWith("REQ-") || requestIdString.length() <= 4) {
            throw new IllegalArgumentException("Invalid request ID format. Expected REQ-1234.");
        }
        try {
            String obfuscatedPart = requestIdString.substring(4);
            long obfuscatedLong = Long.parseLong(obfuscatedPart, RADIX);
            return obfuscatedLong ^ ID_OBFUSCATION_KEY;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid request ID format. Contains invalid characters.");
        }
    }
}