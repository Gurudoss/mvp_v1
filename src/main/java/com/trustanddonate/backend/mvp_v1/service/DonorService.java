package com.trustanddonate.backend.mvp_v1.service;

<<<<<<< HEAD
=======
import com.trustanddonate.backend.mvp_v1.exception.BusinessRuleException;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.DonationRepository;
import com.trustanddonate.backend.mvp_v1.repository.IdempotencyKeyRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.event.DonationCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class DonorService {

    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
<<<<<<< HEAD
    private final RequestTrackingService trackingService;
=======
    private final IdempotencyKeyRepository idempotencyRepo;
    private final ApplicationEventPublisher eventPublisher;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

    public DonorService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
<<<<<<< HEAD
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

=======
            IdempotencyKeyRepository idempotencyRepo,
            ApplicationEventPublisher eventPublisher
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.idempotencyRepo = idempotencyRepo;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public StudentRequest fund(
            User donor,
            Long requestId,
            BigDecimal amount,
            String idempotencyKey
    ) {
        // 1️⃣ Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Donation amount must be positive");
        }

        // 2️⃣ Create request hash (requestId + amount)
        String requestHash = DigestUtils.sha256Hex(
                requestId + ":" + amount.setScale(2, RoundingMode.HALF_UP)
        );

        // 3️⃣ Check idempotency key
        Optional<IdempotencyKey> existing =
                idempotencyRepo.findByKeyAndUser(idempotencyKey, donor);

        if (existing.isPresent()) {
            IdempotencyKey key = existing.get();

            if (!key.getRequestHash().equals(requestHash)) {
                throw new BusinessRuleException(
                        "Idempotency key reused with different request"
                );
            }

            return requestRepo.findById(key.getRequestId())
                    .orElseThrow(() -> new NotFoundException("Request not found"));
        }

        // 4️⃣ Lock request
        StudentRequest req = requestRepo.findByIdForUpdate(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        // 5️⃣ State validation
        RequestStateGuard.ensureCanFund(req.getStatus());

        // 6️⃣ Prevent self funding
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        if (req.getStudent().getId().equals(donor.getId())) {
            throw new BusinessRuleException("Cannot fund your own request");
        }

<<<<<<< HEAD
        BigDecimal newTotal = req.getFundedAmount().add(amount);

        if (newTotal.compareTo(req.getAmountRequested()) > 0) {
            throw new RuntimeException("Funding exceeds request");
=======
        // 7️⃣ Prevent over funding
        BigDecimal remaining =
                req.getAmountRequested().subtract(req.getFundedAmount());

        if (amount.compareTo(remaining) > 0) {
            throw new BusinessRuleException("Donation exceeds remaining amount");
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        }

        // 8️⃣ Apply funding
        BigDecimal newTotal =
                req.getFundedAmount().add(amount).setScale(2, RoundingMode.HALF_UP);

        req.setFundedAmount(newTotal);

<<<<<<< HEAD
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
=======
        if (newTotal.compareTo(req.getAmountRequested()) == 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        // 9️⃣ Save donation
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        donationRepo.save(donation);

        // 🔟 Save idempotency key
        idempotencyRepo.save(
                new IdempotencyKey(
                        idempotencyKey,
                        donor,
                        requestHash,
                        req.getId()
                )
        );
        eventPublisher.publishEvent(
                new DonationCompletedEvent(
                        donation.getId(),
                        req.getId(),
                        donor.getEmail(),
                        donation.getAmount()
    )
);


        return requestRepo.save(req);
    }
    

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

}
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
