package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DonorTransactionResponse {
    private String transactionId;
    private String studentName; // Formatted like "Arun K."
    private String collegeName;
    private BigDecimal amount;
    private LocalDateTime date;
    private String status; // PENDING / VERIFIED
    private String paymentProofUrl;

    public DonorTransactionResponse(String transactionId, String studentName, String collegeName, BigDecimal amount, LocalDateTime date, String status, String paymentProofUrl) {
        this.transactionId = transactionId;
        this.studentName = studentName;
        this.collegeName = collegeName;
        this.amount = amount;
        this.date = date;
        this.status = status;
        this.paymentProofUrl = paymentProofUrl;
    }

    // Getters and Setters
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentProofUrl() { return paymentProofUrl; }
    public void setPaymentProofUrl(String paymentProofUrl) { this.paymentProofUrl = paymentProofUrl; }
}