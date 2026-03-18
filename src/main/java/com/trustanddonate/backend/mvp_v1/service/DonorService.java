package com.trustanddonate.backend.mvp_v1.service;



import com.trustanddonate.backend.mvp_v1.exception.BusinessRuleException;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;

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

    private final RequestTrackingService trackingService;
    private final IdempotencyKeyRepository idempotencyRepo;
    private final ApplicationEventPublisher eventPublisher;


    public DonorService(
            StudentRequestRepository requestRepo,
            DonationRepository donationRepo,
            RequestTrackingService trackingService,
            IdempotencyKeyRepository idempotencyRepo,
            ApplicationEventPublisher eventPublisher
    ) {
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.trackingService = trackingService;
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
        return executeFund(donor, requestId, amount, idempotencyKey, null, null);
    }

    @Transactional
    public StudentRequest fundOnline(
            User donor,
            Long requestId,
            BigDecimal amount,
            String idempotencyKey,
            String razorpayOrderId,
            String razorpayPaymentId
    ) {
        return executeFund(donor, requestId, amount, idempotencyKey, razorpayOrderId, razorpayPaymentId);
    }

    private StudentRequest executeFund(
            User donor,
            Long requestId,
            BigDecimal amount,
            String idempotencyKey,
            String razorpayOrderId,
            String razorpayPaymentId
    ) {
        // 1️⃣ Validate amount (this is the amount the student will receive)
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Donation amount must be positive");
        }

        // 2️⃣ Create request hash (idempotency based on what the student receives)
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

        if (req.getStudent().getId().equals(donor.getId())) {
            throw new BusinessRuleException("Cannot fund your own request");
        }

        // 7️⃣ Prevent over funding
        BigDecimal remaining =
                req.getAmountRequested().subtract(req.getFundedAmount());

        if (amount.compareTo(remaining) > 0) {
            throw new BusinessRuleException("Donation exceeds remaining amount");
        }

        // 8️⃣ Apply funding to the student's request
        BigDecimal newTotal =
                req.getFundedAmount().add(amount);
        req.setFundedAmount(newTotal);

        // If funding is complete, update status
        if (newTotal.compareTo(req.getAmountRequested()) >= 0) {
            req.setStatus(RequestStatus.FUNDED);
        }

        // 9️⃣ Save detailed donation record
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setRequest(req);
        donation.setAmount(amount);
        donation.setRazorpayOrderId(razorpayOrderId);
        donation.setRazorpayPaymentId(razorpayPaymentId);
        Donation savedDonation = donationRepo.save(donation);

        // 🔟 Save idempotency key
        idempotencyRepo.save(
                new IdempotencyKey(
                        idempotencyKey,
                        donor,
                        requestHash,
                        req.getId()
                )
        );

        // 1️⃣1️⃣ Publish event for side-effects (e.g., sending emails)
        eventPublisher.publishEvent(
                new DonationCompletedEvent(
                        donation.getId(),
                        req.getId(),
                        donor.getEmail(),
                        donation.getAmount()
    )
        );

        // 1️⃣2️⃣ Save the updated request
        StudentRequest savedRequest = requestRepo.save(req);

        // 1️⃣3️⃣ Create a tracking event for the public timeline
        trackingService.track(
                savedRequest,
                savedRequest.getStatus(),
                "DONOR",
                "Donation of ₹" + amount.setScale(2, RoundingMode.HALF_UP) + " pledged."
        );

        return savedRequest;
    }

@Transactional(readOnly = true)
public Page<StudentRequest> searchRequests(
        String search,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        Pageable pageable
) {
    String searchPattern = (search != null && !search.isBlank()) ? "%" + search.toLowerCase() + "%" : null;

    return requestRepo.searchForDonor(
            RequestStatus.VERIFIED,
            searchPattern,
            minAmount,
            maxAmount,
            pageable
    );
}

    @Transactional(readOnly = true)
    public StudentRequest getVerifiedRequestById(Long id) {
        return requestRepo.findByIdAndStatus(id, RequestStatus.VERIFIED)
                .orElseThrow(() -> new NotFoundException("Verified request not found or it is not in a viewable state."));
    }

}
