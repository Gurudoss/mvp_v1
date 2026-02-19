package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class RequestTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "request_id")
    @JsonIgnore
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

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public Long getId() {
        return id;
    }

}
