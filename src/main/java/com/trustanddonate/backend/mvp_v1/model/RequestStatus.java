package com.trustanddonate.backend.mvp_v1.model;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)

public enum RequestStatus {
    CREATED,
    VERIFIED,
    FUNDED,
    DISBURSED, // Money transferred to student
    COMPLETED, // Student has uploaded proof of completion
    REJECTED
}
