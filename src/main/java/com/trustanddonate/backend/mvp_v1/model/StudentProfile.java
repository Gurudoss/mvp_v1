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
    @Column(length = 15, nullable = false)
    private String phoneNumber;

    // Basic identity fields
    private String city;
    private String state;

    private boolean verified = false;

    // getters setters
public Long getId() { return id; }


public User getUser() { return user; }
public void setUser(User user) { this.user = user; }       

    public void setFullName(String fullName){ this.fullName = fullName; }
public String getFullName(){ return fullName; }

public void setPhoneNumber(String phoneNumber){ this.phoneNumber = phoneNumber; }
public String getPhoneNumber(){ return phoneNumber; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

}
