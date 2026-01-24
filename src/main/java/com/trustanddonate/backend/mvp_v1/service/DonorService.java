package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    // 🔍 DONOR SEARCH (Day 30)
    public Page<StudentRequest> searchRequests(
            String search,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable
    ) {
        return requestRepo.searchForDonor(
                search,
                minAmount,
                maxAmount,
                pageable
        );
    }

    // 💰 FUND REQUEST
    @Transactional
    public StudentRequest fund(
            User donor,
            Long requestId,
            BigDecimal amount
    ) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        RequestStateGuard.ensureCanFund(req.getStatus());

        if (req.getStudent().getId().equals(donor.getId())) {
            throw new RuntimeException("Cannot fund your own request");
        }

        BigDecimal newTotal = req.getFundedAmount().add(amount);

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            throw new RuntimeException("Funding exceeds requested amount");
        }

        req.setFundedAmount(newTotal);

        if (newTotal.compareTo(req.getAmountRequested()) == 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donationRepo.save(donation);

        return requestRepo.save(req);
    }
}
