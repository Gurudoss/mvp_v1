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
                "Only CREATED requests can be rejected"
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


    public static void ensureCanComplete(RequestStatus status) {
        if (status != RequestStatus.PAYMENT_CONFIRMED) {
            throw new IllegalStateException(
                "Only PAYMENT_CONFIRMED requests can be marked as complete"
            );
        }
    }

    public static void ensureCanDelete(RequestStatus status) {
        if (status != RequestStatus.CREATED) {
            throw new IllegalStateException(
                "Only CREATED requests can be deleted. Verified or processed requests cannot be removed."
            );
        }
    }

    public static void ensureNotAlreadyFunded(RequestStatus status) {
        if (status == RequestStatus.FUNDED) {
            throw new IllegalStateException("Request already funded");
        }
    }


}
