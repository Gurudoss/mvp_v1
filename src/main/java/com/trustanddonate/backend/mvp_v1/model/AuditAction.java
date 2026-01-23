package com.trustanddonate.backend.mvp_v1.model;
import com.trustanddonate.backend.mvp_v1.model.AdminAuditLog;
public enum AuditAction {
    REQUEST_CREATED,
    REQUEST_VERIFIED,
    REQUEST_REJECTED,
    REQUEST_FUNDED,
    DONATION_MADE,
    LOGIN_FAILED
}
