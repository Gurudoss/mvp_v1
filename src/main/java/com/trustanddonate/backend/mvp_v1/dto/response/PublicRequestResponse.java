package com.trustanddonate.backend.mvp_v1.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class PublicRequestResponse {

    // ✅ id — frontend: request.id for donate redirect URL
    private Long id;

    // ✅ studentName — PublicRequest.tsx: request.studentName?.split(' ')[0]
    private String studentName;

    private String collegeName;
    private String course;

    // ✅ purpose — shown in "Why This Funding Helps" section
    private String purpose;

    // ✅ amount — frontend: amount > 0 ? (funded/amount)*100 : 0
    private BigDecimal amount;
    private BigDecimal fundedAmount;

    // ✅ String — frontend: new Date(request.deadline).toLocaleDateString()
    private String deadline;

    // ✅ status — frontend: request.status === 'VERIFIED', 'EXPIRED', 'COMPLETED'
    private String status;
    private String urgency;

    // ✅ FIX: verifications{} — PublicRequest.tsx VerificationBadges component reads this
    // was: badges (VerificationBadgeResponse) — wrong field name
    private Verifications verifications;

    // ✅ FIX: completionUpdate{} — PublicRequest.tsx completionUpdate block reads this
    // was: completionThankYouMessage + completionFeeReceiptUrl — wrong structure
    private CompletionUpdate completionUpdate;

    // ===== GETTERS & SETTERS =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public Verifications getVerifications() { return verifications; }
    public void setVerifications(Verifications verifications) { this.verifications = verifications; }

    public CompletionUpdate getCompletionUpdate() { return completionUpdate; }
    public void setCompletionUpdate(CompletionUpdate completionUpdate) { this.completionUpdate = completionUpdate; }

    // ✅ Verifications inner class — matches PublicRequest.tsx:
    // request.verifications?.collegeConfirmed
    // request.verifications?.feeLetterVerified
    // request.verifications?.identityChecked
    // request.verifications?.guardianContacted
    public static class Verifications {
        private boolean collegeConfirmed;
        private boolean feeLetterVerified;
        private boolean identityChecked;
        private boolean guardianContacted;

        public boolean isCollegeConfirmed() { return collegeConfirmed; }
        public void setCollegeConfirmed(boolean v) { this.collegeConfirmed = v; }

        public boolean isFeeLetterVerified() { return feeLetterVerified; }
        public void setFeeLetterVerified(boolean v) { this.feeLetterVerified = v; }

        public boolean isIdentityChecked() { return identityChecked; }
        public void setIdentityChecked(boolean v) { this.identityChecked = v; }

        public boolean isGuardianContacted() { return guardianContacted; }
        public void setGuardianContacted(boolean v) { this.guardianContacted = v; }
    }

    // ✅ CompletionUpdate inner class — matches PublicRequest.tsx:
    // request.completionUpdate.message
    // request.completionUpdate.documents[].id, .url, .name
    public static class CompletionUpdate {
        private String message;
        private List<CompletionDoc> documents;

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public List<CompletionDoc> getDocuments() { return documents; }
        public void setDocuments(List<CompletionDoc> documents) { this.documents = documents; }
    }

    public static class CompletionDoc {
        private Long id;
        private String url;
        private String name;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}