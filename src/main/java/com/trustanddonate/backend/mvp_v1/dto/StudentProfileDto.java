package com.trustanddonate.backend.mvp_v1.dto;

public class StudentProfileDto {
    private String fullName;
    private String phoneNumber;
    private String collegeName;
    private String course;
    private String city;
    private String state;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName;}

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }


}