package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_audit_logs")
public class AdminAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String actorEmail;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String target;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected AdminAuditLog() {}

    public AdminAuditLog(String actorEmail, String action, String target) {
        this.actorEmail = actorEmail;
        this.action = action;
        this.target = target;
    }

    // getters only (immutable audit log)
    public Long getId() { return id; }
    public String getActorEmail() { return actorEmail; }
    public String getAction() { return action; }
    public String getTarget() { return target; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
