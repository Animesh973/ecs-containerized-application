package com.veridox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class OAuth2CompleteRequest {
    private String email;
    private String username;
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Mobile number must use international E.164 format, e.g. +61412345678")
    private String mobileNumber;
    private String password; // Optional
    private String tempToken; // To verify the email matches the Google login

    public OAuth2CompleteRequest() {}

    public OAuth2CompleteRequest(String email, String username, String password, String tempToken) {
        this.email = email;
        this.username = username;
        this.password = password;
        this.tempToken = tempToken;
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

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTempToken() {
        return tempToken;
    }

    public void setTempToken(String tempToken) {
        this.tempToken = tempToken;
    }
}
