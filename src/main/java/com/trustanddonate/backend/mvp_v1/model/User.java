package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // 💸 DONOR DATA: Basic Info & Trust Layer
    @Column(length = 20)
    private String phoneNumber; // OTP verified phone for Donors

    private boolean isVerifiedDonor = false; // Trust Signal

    // 🔹 Preferences (Optional Smart Feature)
    private String preferredCourse;
    private String preferredLocation;


    // 🔐 DAY 31 — BRUTE FORCE PROTECTION
    @Column(nullable = false)
    private int failedLoginAttempts = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Lock system fields
    @Column(columnDefinition = "BOOLEAN DEFAULT false")
    private boolean accountLocked = false;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime lockUntil;

    // ===== GETTERS / SETTERS =====


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }


    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public boolean isVerifiedDonor() { return isVerifiedDonor; }
    public void setVerifiedDonor(boolean verifiedDonor) { isVerifiedDonor = verifiedDonor; }

    public String getPreferredCourse() { return preferredCourse; }
    public void setPreferredCourse(String preferredCourse) { this.preferredCourse = preferredCourse; }

    public String getPreferredLocation() { return preferredLocation; }
    public void setPreferredLocation(String preferredLocation) { this.preferredLocation = preferredLocation; }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }
    
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }
    
    public void setAccountLocked(boolean accountLocked) {
        this.accountLocked = accountLocked;
    }

    public LocalDateTime getLockUntil() {
        return lockUntil;
    }
    
    public void setLockUntil(LocalDateTime lockUntil) {
        this.lockUntil = lockUntil;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
