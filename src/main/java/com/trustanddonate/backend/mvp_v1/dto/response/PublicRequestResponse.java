package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.util.List;

// STEP 1 & 5: DTO for the Public Request Page
public class PublicRequestResponse {

    private String requestIdString; // e.g., REQ-1042
    private String studentFirstName;
    private String collegeName;
    private String course;
    private BigDecimal amountRequested;
    private BigDecimal fundedAmount;
    private String purpose;
    private String status;
    private VerificationBadgeResponse badges;
    private List<RequestTrackingResponse> timeline;

    // STEP 3 (Trust): Direct College Payment Details
    private String collegeUpiId;
    private String collegeBankAccountDetails;
    private String paymentDisclaimer;
    private String verificationDisclaimer;

    // STEP 5: Student Completion Proof
    private String completionThankYouMessage;
    private String completionFeeReceiptUrl;
    private String completionProofUrl;

    // Getters and Setters
    public String getRequestIdString() { return requestIdString; }
    public void setRequestIdString(String requestIdString) { this.requestIdString = requestIdString; }

    public String getStudentFirstName() { return studentFirstName; }
    public void setStudentFirstName(String studentFirstName) { this.studentFirstName = studentFirstName; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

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

    public List<RequestTrackingResponse> getTimeline() { return timeline; }
    public void setTimeline(List<RequestTrackingResponse> timeline) { this.timeline = timeline; }

    public String getCollegeUpiId() { return collegeUpiId; }
    public void setCollegeUpiId(String collegeUpiId) { this.collegeUpiId = collegeUpiId; }

    public String getCollegeBankAccountDetails() { return collegeBankAccountDetails; }
    public void setCollegeBankAccountDetails(String collegeBankAccountDetails) { this.collegeBankAccountDetails = collegeBankAccountDetails; }

    public String getPaymentDisclaimer() { return paymentDisclaimer; }
    public void setPaymentDisclaimer(String paymentDisclaimer) { this.paymentDisclaimer = paymentDisclaimer; }

    public String getVerificationDisclaimer() { return verificationDisclaimer; }
    public void setVerificationDisclaimer(String verificationDisclaimer) { this.verificationDisclaimer = verificationDisclaimer; }

    public String getCompletionThankYouMessage() { return completionThankYouMessage; }
    public void setCompletionThankYouMessage(String completionThankYouMessage) { this.completionThankYouMessage = completionThankYouMessage; }

    public String getCompletionFeeReceiptUrl() { return completionFeeReceiptUrl; }
    public void setCompletionFeeReceiptUrl(String completionFeeReceiptUrl) { this.completionFeeReceiptUrl = completionFeeReceiptUrl; }

    public String getCompletionProofUrl() { return completionProofUrl; }
    public void setCompletionProofUrl(String completionProofUrl) { this.completionProofUrl = completionProofUrl; }
}