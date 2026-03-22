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
    @JoinColumn(name = "donor_id", nullable = true) // Allow null for anonymous donors
    private User donor;

    @ManyToOne
    private StudentRequest request;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // 🔹 Transaction Data
    @Column(name = "transaction_id", unique = true)
    private String transactionId;

    private LocalDateTime donatedAt = LocalDateTime.now();

    // STEP 3: Concierge MVP fields
    private String paymentScreenshotPath;

    private boolean verified = false;

    private String anonymousDonorName;
    private String anonymousDonorEmail;

    private String razorpayOrderId;
    private String razorpayPaymentId;

    // GETTERS / SETTERS

    public Long getId() { return id; }

    public User getDonor() { return donor; }
    public void setDonor(User donor) { this.donor = donor; }

    public StudentRequest getRequest() { return request; }
    public void setRequest(StudentRequest request) { this.request = request; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public LocalDateTime getDonatedAt() { return donatedAt; }

    public LocalDateTime getCreatedAt() { return donatedAt; }

    public String getPaymentScreenshotPath() { return paymentScreenshotPath; }
    public void setPaymentScreenshotPath(String paymentScreenshotPath) { this.paymentScreenshotPath = paymentScreenshotPath; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public String getAnonymousDonorName() { return anonymousDonorName; }
    public void setAnonymousDonorName(String anonymousDonorName) { this.anonymousDonorName = anonymousDonorName; }

    public String getAnonymousDonorEmail() { return anonymousDonorEmail; }
    public void setAnonymousDonorEmail(String anonymousDonorEmail) { this.anonymousDonorEmail = anonymousDonorEmail; }

    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }

    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }

}
