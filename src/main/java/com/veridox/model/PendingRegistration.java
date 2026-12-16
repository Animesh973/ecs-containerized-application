package com.veridox.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDateTime;

@Document(collection = "pending_registrations")
public class PendingRegistration {

    @Id
    private String email;
    private String username;
    private String password;
    private String role;
    private String otp;
    private LocalDateTime otpExpiryTime;

    @Indexed(expireAfter = "15m")
    private Instant createdAt;

    public PendingRegistration() {}

    public PendingRegistration(
            String email,
            String username,
            String password,
            String role,
            String otp,
            LocalDateTime otpExpiryTime,
            Instant createdAt) {
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = role;
        this.otp = otp;
        this.otpExpiryTime = otpExpiryTime;
        this.createdAt = createdAt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public LocalDateTime getOtpExpiryTime() {
        return otpExpiryTime;
    }

    public void setOtpExpiryTime(LocalDateTime otpExpiryTime) {
        this.otpExpiryTime = otpExpiryTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public User toVerifiedUser() {
        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        user.setVerified(true);
        user.setOtp(null);
        return user;
    }
}
