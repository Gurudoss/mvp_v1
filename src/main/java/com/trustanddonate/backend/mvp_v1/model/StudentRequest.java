    package com.trustanddonate.backend.mvp_v1.model;

    import jakarta.persistence.*;
    import java.math.BigDecimal;
    import java.time.LocalDate;
    import java.time.LocalDateTime;

    @Entity
    @Table(
        name = "student_requests",
        indexes = {
            @Index(name = "idx_request_status", columnList = "status"),
            @Index(name = "idx_request_deadline", columnList = "deadline"),
            @Index(name = "idx_request_created", columnList = "createdAt")
        }
        )

    public class StudentRequest {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "student_id", nullable = false)
        private User student;

        @Column(nullable = false, precision =12, scale=2)
        private BigDecimal amountRequested;

        @Column(nullable = false, precision=12, scale =2)
        private BigDecimal fundedAmount = BigDecimal.ZERO;

        @Column(nullable = false, columnDefinition = "TEXT")
        private String purpose;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private RequestStatus status = RequestStatus.CREATED;

        private LocalDate deadline;

        private LocalDateTime createdAt = LocalDateTime.now();

        // ✅ GETTERS / SETTERS

        public Long getId() { return id; }

        public User getStudent() { return student; }
        public void setStudent(User student) { this.student = student; }

        public BigDecimal getAmountRequested() { return amountRequested; }
        public void setAmountRequested(BigDecimal amountRequested) {
            this.amountRequested = amountRequested;
        }

        public BigDecimal getFundedAmount() { return fundedAmount; }
        public void setFundedAmount(BigDecimal fundedAmount) {
            this.fundedAmount = fundedAmount;
        }

        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }

        public RequestStatus getStatus() { return status; }
        public void setStatus(RequestStatus status) { this.status = status; }

        public LocalDate getDeadline() { return deadline; }
        public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

        public LocalDateTime getCreatedAt() { return createdAt; }
    }
