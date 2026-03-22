package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PublicRequestResponse {

    private String requestIdString;
    private String studentFirstName;
    private String collegeName;
    private String course;
    private String year;
    private BigDecimal totalFees;
    private LocalDate deadline;
    private BigDecimal amountRequested;
    private BigDecimal fundedAmount;
    private String purpose;
    private String status;
    private VerificationBadgeResponse badges;
    private String verificationDisclaimer;
    private String paymentDisclaimer;
    private List<RequestTrackingResponse> timeline;
    private String completionThankYouMessage;
    private String completionFeeReceiptUrl;
    private String profilePhotoUrl;

    // Getters and Setters

    public String getRequestIdString() { return requestIdString; }
    public void setRequestIdString(String requestIdString) { this.requestIdString = requestIdString; }

    public String getStudentFirstName() { return studentFirstName; }
    public void setStudentFirstName(String studentFirstName) { this.studentFirstName = studentFirstName; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public BigDecimal getTotalFees() { return totalFees; }
    public void setTotalFees(BigDecimal totalFees) { this.totalFees = totalFees; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public BigDecimal getAmountRequested() { return amountRequested; }
    public void setAmountRequested(BigDecimal amountRequested) { this.amountRequested = amountRequested; }

    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public VerificationBadgeResponse getBadges() { return badges; }
    public void setBadges(VerificationBadgeResponse badges) { this.badges = badges; }

    public String getVerificationDisclaimer() { return verificationDisclaimer; }
    public void setVerificationDisclaimer(String verificationDisclaimer) { this.verificationDisclaimer = verificationDisclaimer; }

    public String getPaymentDisclaimer() { return paymentDisclaimer; }
    public void setPaymentDisclaimer(String paymentDisclaimer) { this.paymentDisclaimer = paymentDisclaimer; }

    public List<RequestTrackingResponse> getTimeline() { return timeline; }
    public void setTimeline(List<RequestTrackingResponse> timeline) { this.timeline = timeline; }

    public String getCompletionThankYouMessage() { return completionThankYouMessage; }
    public void setCompletionThankYouMessage(String completionThankYouMessage) { this.completionThankYouMessage = completionThankYouMessage; }

    public String getCompletionFeeReceiptUrl() { return completionFeeReceiptUrl; }
    public void setCompletionFeeReceiptUrl(String completionFeeReceiptUrl) { this.completionFeeReceiptUrl = completionFeeReceiptUrl; }

    public String getProfilePhotoUrl() { return profilePhotoUrl; }
    public void setProfilePhotoUrl(String profilePhotoUrl) { this.profilePhotoUrl = profilePhotoUrl; }
}