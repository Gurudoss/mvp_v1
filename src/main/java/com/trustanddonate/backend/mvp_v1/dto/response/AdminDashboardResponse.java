package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;

public class AdminDashboardResponse {

    // 🔹 Dashboard Metrics
    private long totalStudents;
    private long totalFunded;     // Fully funded / Disbursed / Completed
    private BigDecimal totalMoneyFlow;
    private long pendingCases;    // Needs Admin Action

    public AdminDashboardResponse(long totalStudents, long totalFunded, BigDecimal totalMoneyFlow, long pendingCases) {
        this.totalStudents = totalStudents;
        this.totalFunded = totalFunded;
        this.totalMoneyFlow = totalMoneyFlow;
        this.pendingCases = pendingCases;
    }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getTotalFunded() { return totalFunded; }
    public void setTotalFunded(long totalFunded) { this.totalFunded = totalFunded; }
    public BigDecimal getTotalMoneyFlow() { return totalMoneyFlow; }
    public void setTotalMoneyFlow(BigDecimal totalMoneyFlow) { this.totalMoneyFlow = totalMoneyFlow; }
    public long getPendingCases() { return pendingCases; }
    public void setPendingCases(long pendingCases) { this.pendingCases = pendingCases; }
}