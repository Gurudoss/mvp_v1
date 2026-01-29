package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User donor;

    @ManyToOne
    private StudentRequest request;

    @Column(nullable = false, precision=12, scale =2)
    private BigDecimal amount;

    private LocalDateTime donatedAt = LocalDateTime.now();

    // ✅ GETTERS / SETTERS

    public Long getId() { return id; }

    public User getDonor() { return donor; }
    public void setDonor(User donor) { this.donor = donor; }

    public StudentRequest getRequest() { return request; }
    public void setRequest(StudentRequest request) { this.request = request; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getDonatedAt() { return donatedAt; }
}
