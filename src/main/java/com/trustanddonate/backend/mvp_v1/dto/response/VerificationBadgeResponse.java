package com.trustanddonate.backend.mvp_v1.dto.response;

// STEP 2: Verification Badge System
public class VerificationBadgeResponse {
    private boolean collegeConfirmed;
    private boolean feeDemandLetterVerified;
    private boolean identityChecked;
    private boolean guardianContacted;

    // Getters and Setters
    public boolean isCollegeConfirmed() { return collegeConfirmed; }
    public void setCollegeConfirmed(boolean collegeConfirmed) { this.collegeConfirmed = collegeConfirmed; }

    public boolean isFeeDemandLetterVerified() { return feeDemandLetterVerified; }
    public void setFeeDemandLetterVerified(boolean feeDemandLetterVerified) { this.feeDemandLetterVerified = feeDemandLetterVerified; }

    public boolean isIdentityChecked() { return identityChecked; }
    public void setIdentityChecked(boolean identityChecked) { this.identityChecked = identityChecked; }

    public boolean isGuardianContacted() { return guardianContacted; }
    public void setGuardianContacted(boolean guardianContacted) { this.guardianContacted = guardianContacted; }
}