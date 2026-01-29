package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import java.time.LocalDateTime;

@Entity
@Table(name = "admin_audit_logs")
public class AdminAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String actorEmail;
    private String action;
    private String target;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected AdminAuditLog() {}

    public AdminAuditLog(String actorEmail, String action, String target) {
        this.actorEmail = actorEmail;
        this.action = action;
        this.target = target;
    }

    public Long getId() { return id; }
    public String getActorEmail() { return actorEmail; }
    public String getAction() { return action; }
    public String getTarget() { return target; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
