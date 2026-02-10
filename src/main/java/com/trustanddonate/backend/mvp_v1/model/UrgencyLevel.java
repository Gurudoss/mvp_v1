package com.trustanddonate.backend.mvp_v1.model;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)

public enum UrgencyLevel {
    LOW,
    MEDIUM,
    HIGH
}
