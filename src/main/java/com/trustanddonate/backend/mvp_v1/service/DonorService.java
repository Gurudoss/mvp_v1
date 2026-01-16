package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class DonorService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;

    public DonorService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
    }

    @Transactional
    public StudentRequest fund(
            User donor,
            Long requestId,
            BigDecimal amount
    ) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔐 Only VERIFIED requests
        if (req.getStatus() != RequestStatus.VERIFIED) {
            throw new RuntimeException("Request not open for funding");
        }

        // 🔐 Donor cannot fund own request
        if (req.getStudent().getId().equals(donor.getId())) {
            throw new RuntimeException("Cannot fund your own request");
        }

        // 💰 Update funded amount
        BigDecimal newTotal =
                req.getFundedAmount().add(amount);

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            throw new RuntimeException("Funding exceeds required amount");
        }

        req.setFundedAmount(newTotal);

        // ✅ Fully funded
        if (newTotal.compareTo(req.getAmountRequested()) == 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        // 🧾 Save donation
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donationRepo.save(donation);

        return requestRepo.save(req);
    }
}
