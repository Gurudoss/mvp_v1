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
import java.util.List;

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

    // ✅ Donor can view only VERIFIED requests
    public Page<StudentRequest> viewVerifiedRequests(Pageable pageable) {
        return requestRepo.findByStatus(RequestStatus.VERIFIED,pageable);
    }

    // 💰 Fund a student request
    @Transactional
    public StudentRequest fund(
            User donor,
            Long requestId,
            BigDecimal amount
    ) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔒 State rule (only VERIFIED)
        RequestStateGuard.ensureCanFund(req.getStatus());

        // 🔒 Donor cannot fund own request
        if (req.getStudent().getId().equals(donor.getId())) {
            throw new RuntimeException("Cannot fund your own request");
        }

        // 💰 Calculate new funded amount
        BigDecimal newTotal = req.getFundedAmount().add(amount);

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            throw new RuntimeException("Funding exceeds requested amount");
        }

        req.setFundedAmount(newTotal);

        // ✅ Fully funded → update status
        if (newTotal.compareTo(req.getAmountRequested()) == 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        // 🧾 Save donation record
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donationRepo.save(donation);

        return requestRepo.save(req);
    }
}
