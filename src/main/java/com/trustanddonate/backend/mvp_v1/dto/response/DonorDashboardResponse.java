package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class DonorDashboardResponse {

    private String donorName;
    private boolean verifiedDonor; // 🔹 Trust Layer
    
    // 🔹 Activity Metrics
    private BigDecimal totalDonatedAmount;
    private long studentsSupportedCount;
    
    // 🔹 Transaction History
    private List<DonorTransactionResponse> donationHistory;

    public DonorDashboardResponse(String donorName, boolean verifiedDonor, BigDecimal totalDonatedAmount, long studentsSupportedCount, List<DonorTransactionResponse> donationHistory) {
        this.donorName = donorName;
        this.verifiedDonor = verifiedDonor;
        this.totalDonatedAmount = totalDonatedAmount;
        this.studentsSupportedCount = studentsSupportedCount;
        this.donationHistory = donationHistory;
    }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public boolean isVerifiedDonor() { return verifiedDonor; }
    public void setVerifiedDonor(boolean verifiedDonor) { this.verifiedDonor = verifiedDonor; }

    public BigDecimal getTotalDonatedAmount() { return totalDonatedAmount; }
    public void setTotalDonatedAmount(BigDecimal totalDonatedAmount) { this.totalDonatedAmount = totalDonatedAmount; }

    public long getStudentsSupportedCount() { return studentsSupportedCount; }
    public void setStudentsSupportedCount(long studentsSupportedCount) { this.studentsSupportedCount = studentsSupportedCount; }

    public List<DonorTransactionResponse> getDonationHistory() { return donationHistory; }
    public void setDonationHistory(List<DonorTransactionResponse> donationHistory) { this.donationHistory = donationHistory; }
}