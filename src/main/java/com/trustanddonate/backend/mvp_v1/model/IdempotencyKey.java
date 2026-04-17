package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// Used to prevent double-spending or duplicate submissions
@Entity
@Table(
    name = "idempotency_keys",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"idempotency_key", "user_id"})
    }
)
public class IdempotencyKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String key;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    // Used to detect same key with different payload
    @Column(nullable = false, length = 64)
    private String requestHash;

    // Stores request result snapshot (simple version)
    @Column(nullable = false)
    private Long requestId; // StudentRequest ID

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected IdempotencyKey() {}

    public IdempotencyKey(
            String key,
            User user,
            String requestHash,
            Long requestId
    ) {
        this.key = key;
        this.user = user;
        this.requestHash = requestHash;
        this.requestId = requestId;
    }

    // ===== GETTERS =====

    public String getKey() {
        return key;
    }

    public User getUser() {
        return user;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public Long getRequestId() {
        return requestId;
    }
}
