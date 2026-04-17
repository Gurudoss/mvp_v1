package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class DonorDashboardResponse {

    private String donorName;
    private boolean verifiedDonor; // 🔹 Trust Layer
    
    // 🔹 Activity Metrics
    private BigDecimal totalDonated;
    private long studentsSupported;
    
    // 🔹 Transaction History
    private List<DonorTransactionResponse> donationHistory;

    public DonorDashboardResponse(String donorName, boolean verifiedDonor, BigDecimal totalDonated, long studentsSupported, List<DonorTransactionResponse> donationHistory) {
        this.donorName = donorName;
        this.verifiedDonor = verifiedDonor;
        this.totalDonated = totalDonated;
        this.studentsSupported = studentsSupported;
        this.donationHistory = donationHistory;
    }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public boolean isVerifiedDonor() { return verifiedDonor; }
    public void setVerifiedDonor(boolean verifiedDonor) { this.verifiedDonor = verifiedDonor; }

    public BigDecimal getTotalDonated() { return totalDonated; }
    public void setTotalDonated(BigDecimal totalDonated) { this.totalDonated = totalDonated; }

    public long getStudentsSupported() { return studentsSupported; }
    public void setStudentsSupported(long studentsSupported) { this.studentsSupported = studentsSupported; }

    public List<DonorTransactionResponse> getDonationHistory() { return donationHistory; }
    public void setDonationHistory(List<DonorTransactionResponse> donationHistory) { this.donationHistory = donationHistory; }
}