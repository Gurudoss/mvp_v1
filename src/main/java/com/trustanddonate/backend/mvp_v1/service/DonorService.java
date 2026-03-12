package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DonorService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
    private final RequestTrackingService trackingService;

    

    public DonorService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
            RequestTrackingService trackingService
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
    }

    // Donor can view only VERIFIED requests
    public StudentRequest getVerifiedRequestById(Long id) {
        return requestRepo
            .findByIdAndStatus(id, RequestStatus.VERIFIED)
            .orElseThrow(() -> new RuntimeException("Request not found"));
}

    public List<StudentRequest> viewVerifiedRequests() {
        return requestRepo.findByStatus(RequestStatus.VERIFIED);
    }

    // Fund a student request
    @Transactional
    public StudentRequest fund(
            User donor,
            Long requestId,
            BigDecimal amount
    ) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // State rule (only VERIFIED)
        RequestStateGuard.ensureCanFund(req.getStatus());

        // Donor cannot fund own request
        if (req.getStudent().getId().equals(donor.getId())) {
            throw new RuntimeException("Cannot fund your own request");
        }

        // 💰 Calculate new funded amount
        BigDecimal newTotal = req.getFundedAmount().add(amount);

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            throw new RuntimeException("Funding exceeds requested amount");
        }

        req.setFundedAmount(newTotal);

        // Fully funded -> update status
        if (newTotal.compareTo(req.getAmountRequested()) == 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        // Save donation record
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donationRepo.save(donation);

        // SAVE REQUEST FIRST
        StudentRequest saved = requestRepo.save(req);

        // TRACK BEFORE RETURN
        trackingService.track(
                saved,
                saved.getStatus(),
                "DONOR",
                "Donation received: ₹" + amount
        );

        if (saved.getStatus() == RequestStatus.FUNDED) {
            trackingService.track(saved, RequestStatus.FUNDED, "SYSTEM", "Request fully funded!");
        }

        // RETURN LAST
        return saved;
    }
}
