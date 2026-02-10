package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RequestTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private StudentRequest request;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private String actorRole;
    private String message;

    private LocalDateTime createdAt = LocalDateTime.now();

    public void setRequest(StudentRequest request) {
        this.request = request;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public void setActorRole(String actorRole) {
        this.actorRole = actorRole;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public StudentRequest getRequest() {
        return request;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public String getActorRole() {
        return actorRole;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
