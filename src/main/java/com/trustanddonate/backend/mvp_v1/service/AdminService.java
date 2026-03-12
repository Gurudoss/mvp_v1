package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
    private final RequestTrackingService trackingService;
    private final FileStorageService fileStorageService;

    public AdminService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
            RequestTrackingService trackingService,
            FileStorageService fileStorageService
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
        this.fileStorageService = fileStorageService;
    }

    public List<StudentRequest> getAllRequests() {
        return requestRepo.findAll();
    }

    public StudentRequest getRequestById(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    // VERIFY REQUEST
    public StudentRequest verifyRequest(Long requestId, User admin) {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        req.setStatus(RequestStatus.VERIFIED);
        req.setVerifiedBy(admin.getEmail());
        req.setVerifiedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);

        trackingService.track(
                saved,
                RequestStatus.VERIFIED,
                "ADMIN",
                "Request verified by admin"
        );

        return saved;
    }

    // REJECT REQUEST
    public void rejectRequest(Long requestId, User admin, String reason) {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        req.setStatus(RequestStatus.REJECTED);
        req.setRejectionReason(reason);

        requestRepo.save(req);

        trackingService.track(
                req,
                RequestStatus.REJECTED,
                "ADMIN",
                "Request rejected: " + reason
        );
    }

    public List<Donation> getUnverifiedDonations() {
        return donationRepo.findByVerified(false);
    }

    // VERIFY DONATION
    @Transactional
    public void verifyDonation(Long donationId, User admin) {

        Donation donation = donationRepo.findById(donationId)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        donation.setVerified(true);

        StudentRequest req = donation.getRequest();

        BigDecimal newTotal =
                req.getFundedAmount().add(donation.getAmount());

        req.setFundedAmount(newTotal);

        if (newTotal.compareTo(req.getAmountRequested()) >= 0) {

            req.setStatus(RequestStatus.FUNDED);

            trackingService.track(
                    req,
                    RequestStatus.FUNDED,
                    "SYSTEM",
                    "Request fully funded"
            );
        }

        donationRepo.save(donation);
        requestRepo.save(req);
    }

    // MARK DISBURSED
    @Transactional
    public StudentRequest markTransferCompleted(Long requestId, User admin) {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.FUNDED) {
            throw new RuntimeException("Request must be fully funded");
        }

        req.setStatus(RequestStatus.DISBURSED);
        req.setDisbursed(true);
        req.setDisbursedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);

        trackingService.track(
                saved,
                RequestStatus.DISBURSED,
                "ADMIN",
                "Funds transferred to institution"
        );

        return saved;
    }

    public void postPublicUpdate(Long requestId, User admin, String message) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        trackingService.track(
                req,
                req.getStatus(), // Use the current status
                "ADMIN",
                message
        );
    }

    // ADMIN UPLOAD RECEIPT
    @Transactional
    public StudentRequest uploadReceipt(
            Long requestId,
            User admin,
            MultipartFile receipt
    ) throws Exception {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        String path = fileStorageService.saveFile(receipt);

        req.setFeeReceiptPath(path);
        req.setReceiptUploadedBy("ADMIN");
        req.setStatus(RequestStatus.COMPLETED);
        req.setCompletedAt(LocalDateTime.now());

        StudentRequest saved = requestRepo.save(req);

        trackingService.track(
                saved,
                RequestStatus.COMPLETED,
                "ADMIN",
                "Admin uploaded college fee receipt"
        );

        return saved;
    }
}