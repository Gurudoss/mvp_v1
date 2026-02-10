package com.trustanddonate.backend.mvp_v1.model;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)

public enum RequestStatus {
    CREATED,
    VERIFIED,
    FUNDED,
    PAID,
    REJECTED
}
