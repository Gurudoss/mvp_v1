package com.trustanddonate.backend.mvp_v1.service.guard;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;

public class RequestStateGuard {

    public static void ensureCanVerify(RequestStatus current) {
        if (current != RequestStatus.CREATED) {
            throw new IllegalStateException(
                "Only CREATED requests can be verified"
            );
        }
    }

    public static void ensureCanReject(RequestStatus current) {
        if (current != RequestStatus.CREATED) {
            throw new IllegalStateException(
                "Only CREATED requests can be rejected"
            );
        }
    }
}
