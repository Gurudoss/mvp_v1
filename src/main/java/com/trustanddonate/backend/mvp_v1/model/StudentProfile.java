package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;

@org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String fullName;
    private String collegeName;
    private String course;
    private String yearOfStudy;
    @Column(length = 15, nullable = false)
    private String phoneNumber;

    private boolean verified = false;

    // Fields for direct college payment
    @Column(length = 255)
    private String collegeUpiId;
    @Column(length = 500)
    private String collegeBankAccountDetails;

    // getters setters
public Long getId() { return id; }


public User getUser() { return user; }
public void setUser(User user) { this.user = user; }       

    public void setFullName(String fullName){ this.fullName = fullName; }
public String getFullName(){ return fullName; }

public void setCollegeName(String collegeName){ this.collegeName = collegeName; }
public String getCollegeName(){ return collegeName; }

public void setCourse(String course){ this.course = course; }
public String getCourse(){ return course; }

public void setYearOfStudy(String yearOfStudy){ this.yearOfStudy = yearOfStudy; }
public String getYearOfStudy(){ return yearOfStudy; }

public void setPhoneNumber(String phoneNumber){ this.phoneNumber = phoneNumber; }
public String getPhoneNumber(){ return phoneNumber; }

public String getCollegeUpiId() { return collegeUpiId; }
public void setCollegeUpiId(String collegeUpiId) { this.collegeUpiId = collegeUpiId; }

public String getCollegeBankAccountDetails() { return collegeBankAccountDetails; }
public void setCollegeBankAccountDetails(String collegeBankAccountDetails) { this.collegeBankAccountDetails = collegeBankAccountDetails; }

}
