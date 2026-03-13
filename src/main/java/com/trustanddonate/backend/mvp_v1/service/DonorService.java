package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;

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

    public List<StudentRequest> viewVerifiedRequests() {
        return requestRepo.findByStatus(RequestStatus.VERIFIED);
    }

    public StudentRequest getVerifiedRequestById(Long id) {
        return requestRepo.findByIdAndStatus(id, RequestStatus.VERIFIED)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    @Transactional
    public StudentRequest fund(User donor, Long requestId, BigDecimal amount) {

        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        RequestStateGuard.ensureCanFund(req.getStatus());

        if (req.getStudent().getId().equals(donor.getId())) {
            throw new RuntimeException("Cannot fund your own request");
        }

        BigDecimal newTotal = req.getFundedAmount().add(amount);

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            throw new RuntimeException("Funding exceeds request");
        }

        req.setFundedAmount(newTotal);

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);

        donationRepo.save(donation);

        StudentRequest saved = requestRepo.save(req);

        trackingService.track(
                saved,
                saved.getStatus(),
                "DONOR",
                "Donation pledged: ₹" + amount
        );

        return saved;
    }
}