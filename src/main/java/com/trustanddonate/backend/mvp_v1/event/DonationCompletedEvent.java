package com.trustanddonate.backend.mvp_v1.event;

import java.math.BigDecimal;

public record DonationCompletedEvent(
        Long donationId,
        Long requestId,
        String donorEmail,
        BigDecimal amount
) {}
