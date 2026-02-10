package com.trustanddonate.backend.mvp_v1.service.guard;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;

public final class RequestStateGuard {

    private RequestStateGuard() {
        // prevent instantiation
    }

    public static void ensureCanVerify(RequestStatus status) {
        if (status != RequestStatus.CREATED) {
            throw new IllegalStateException(
                "Only CREATED requests can be verified"
            );
        }
    }

    public static void ensureCanReject(RequestStatus status) {
        if (status != RequestStatus.CREATED) {
            throw new IllegalStateException(
                "Cannot fund request in satus " + status
            );
        }
    }

    public static void ensureCanFund(RequestStatus status) {
        if (status != RequestStatus.VERIFIED) {
            throw new IllegalStateException(
                "Only VERIFIED requests can be funded"
            );
        }
    }
}
