package com.trustanddonate.backend.mvp_v1.model;

public enum RequestStatus {
    CREATED,
    VERIFIED,
    REJECTED,
    FUNDED,
    PAYMENT_SUBMITTED,    // ✅ NEW — donor submitted payment, awaiting admin confirm
    PAYMENT_CONFIRMED,
    COMPLETED,
    EXPIRED
}