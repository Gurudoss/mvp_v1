package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.exception.BusinessRuleException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;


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

    // 🔍 DONOR SEARCH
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

    // 💰 FUND REQUEST — DAY 34 SAFE MONEY + CONCURRENCY
    @Transactional
    public StudentRequest fund(
            User donor,
            Long requestId,
            BigDecimal amount
    ) {
        // 1️⃣ Lock & load request FIRST
        StudentRequest req = requestRepo.findByIdForUpdate(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        // 2️⃣ State validation
        RequestStateGuard.ensureCanFund(req.getStatus());

        // 3️⃣ Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Donation amount must be positive");
        }

        // 4️⃣ Prevent self-funding
        if (req.getStudent().getId().equals(donor.getId())) {
            throw new IllegalStateException("Cannot fund your own request");
        }

        // 5️⃣ Prevent overfunding
        BigDecimal remaining =
                req.getAmountRequested().subtract(req.getFundedAmount());

        if (amount.compareTo(remaining) > 0) {
            throw new BusinessRuleException("Donation exceeds remaining amount");
        }

        // 6️⃣ Apply funding
        BigDecimal newTotal = req.getFundedAmount()
        .add(amount)
        .setScale(2, RoundingMode.HALF_UP);

        if (newTotal.compareTo(req.getAmountRequested()) == 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        // 7️⃣ Log donation
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        donationRepo.save(donation);

        // 8️⃣ Persist updated request
        return requestRepo.save(req);
    }
}
