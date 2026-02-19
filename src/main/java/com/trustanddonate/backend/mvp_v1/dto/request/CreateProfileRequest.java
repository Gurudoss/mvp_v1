package com.trustanddonate.backend.mvp_v1.dto.request;

public class CreateProfileRequest {

    private String fullName;
    private String collegeName;
    private String course;
    private String yearOfStudy;
    private String phoneNumber;

    public String getFullName() { return fullName; }
    public String getCollegeName() { return collegeName; }
    public String getCourse() { return course; }
    public String getYearOfStudy() { return yearOfStudy; }
    public String getPhoneNumber() { return phoneNumber; }
}
