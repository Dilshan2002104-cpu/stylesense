package com.stylesense.spring.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for user registration requests
 */
public class UserRegistrationDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    @NotBlank(message = "Display name is required")
    @Size(min = 2, max = 50, message = "Display name must be between 2 and 50 characters")
    private String displayName;

    private String phoneNumber;

    @JsonProperty("acceptTerms")
    private boolean acceptTerms = false;

    @JsonProperty("allowMarketing")
    private boolean allowMarketing = false;

    // Default constructor
    public UserRegistrationDTO() {}

    // Constructor
    public UserRegistrationDTO(String email, String password, String displayName) {
        this.email = email;
        this.password = password;
        this.displayName = displayName;
    }

    // Getters and Setters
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

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isAcceptTerms() {
        return acceptTerms;
    }

    public void setAcceptTerms(boolean acceptTerms) {
        this.acceptTerms = acceptTerms;
    }
    
    // Alternative setter for String to Boolean conversion
    public void setAcceptTerms(String acceptTerms) {
        this.acceptTerms = Boolean.parseBoolean(acceptTerms);
    }

    public boolean isAllowMarketing() {
        return allowMarketing;
    }

    public void setAllowMarketing(boolean allowMarketing) {
        this.allowMarketing = allowMarketing;
    }
    
    // Alternative setter for String to Boolean conversion
    public void setAllowMarketing(String allowMarketing) {
        this.allowMarketing = Boolean.parseBoolean(allowMarketing);
    }

    @Override
    public String toString() {
        return "UserRegistrationDTO{" +
                "email='" + email + '\'' +
                ", displayName='" + displayName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", acceptTerms=" + acceptTerms +
                '}';
    }
}