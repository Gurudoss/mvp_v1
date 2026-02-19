package com.trustanddonate.backend.mvp_v1.dto.request;

public class CreateProfileRequest {

    private String fullName;
    private String collegeName;
    private String course;
    private String yearOfStudy;
    private String phoneNumber;
    private String collegeUpiId;
    private String collegeBankAccountDetails;

    // Getters and Setters
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getCollegeName() {
        return collegeName;
    }
    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getCourse() {
        return course;
    }
    public void setCourse(String course) {
        this.course = course;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }
    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCollegeUpiId() {
        return collegeUpiId;
    }
    public void setCollegeUpiId(String collegeUpiId) {
        this.collegeUpiId = collegeUpiId;
    }

    public String getCollegeBankAccountDetails() {
        return collegeBankAccountDetails;
    }
    public void setCollegeBankAccountDetails(String collegeBankAccountDetails) {
        this.collegeBankAccountDetails = collegeBankAccountDetails;
    }
}