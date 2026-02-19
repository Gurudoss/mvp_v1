package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;

public class AdminDonationResponse {

    private Long id;
    private BigDecimal amount;
    private String anonymousDonorName;
    private String anonymousDonorEmail;
    private String paymentScreenshotUrl;
    private Long requestId;
    private String studentName;

    //<editor-fold desc="Getters and Setters">
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getAnonymousDonorName() {
        return anonymousDonorName;
    }

    public void setAnonymousDonorName(String anonymousDonorName) {
        this.anonymousDonorName = anonymousDonorName;
    }

    public String getAnonymousDonorEmail() {
        return anonymousDonorEmail;
    }

    public void setAnonymousDonorEmail(String anonymousDonorEmail) {
        this.anonymousDonorEmail = anonymousDonorEmail;
    }

    public String getPaymentScreenshotUrl() {
        return paymentScreenshotUrl;
    }

    public void setPaymentScreenshotUrl(String paymentScreenshotUrl) {
        this.paymentScreenshotUrl = paymentScreenshotUrl;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    //</editor-fold>
}