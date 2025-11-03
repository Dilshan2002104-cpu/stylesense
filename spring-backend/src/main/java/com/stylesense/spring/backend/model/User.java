package com.stylesense.spring.backend.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.ServerTimestamp;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * User entity representing a StyleSense user stored in Firestore
 * This is the core user model with authentication and basic profile information
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class User {

    @DocumentId
    private String uid; // Firebase User ID (primary key)

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @Size(min = 2, max = 50, message = "Display name must be between 2 and 50 characters")
    private String displayName;

    private String photoURL;

    private String phoneNumber;

    @JsonProperty("isEmailVerified")
    private boolean isEmailVerified;

    @JsonProperty("isActive")
    private boolean isActive = true;

    private String provider; // email, google, facebook, apple

    private Map<String, Object> providerData;

    @ServerTimestamp
    private Timestamp createdAt;

    @ServerTimestamp
    private Timestamp updatedAt;

    private Timestamp lastLoginAt;

    // User role for authorization
    private String role = "USER"; // USER, PREMIUM_USER, STYLIST, ADMIN

    // Quick access to user preferences
    private List<String> preferredStyles;
    private List<String> favoriteColors;
    private String budgetRange;

    // Privacy settings
    private boolean isProfilePublic = true;
    private boolean allowNotifications = true;

    // Default constructor (required for Firestore)
    public User() {}

    // Constructor for user registration
    public User(String uid, String email, String displayName, String provider) {
        this.uid = uid;
        this.email = email;
        this.displayName = displayName;
        this.provider = provider;
        this.isActive = true;
        this.role = "USER";
        this.isProfilePublic = true;
        this.allowNotifications = true;
    }

    // Getters and Setters

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPhotoURL() {
        return photoURL;
    }

    public void setPhotoURL(String photoURL) {
        this.photoURL = photoURL;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        isEmailVerified = emailVerified;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public Map<String, Object> getProviderData() {
        return providerData;
    }

    public void setProviderData(Map<String, Object> providerData) {
        this.providerData = providerData;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Timestamp getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Timestamp lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<String> getPreferredStyles() {
        return preferredStyles;
    }

    public void setPreferredStyles(List<String> preferredStyles) {
        this.preferredStyles = preferredStyles;
    }

    public List<String> getFavoriteColors() {
        return favoriteColors;
    }

    public void setFavoriteColors(List<String> favoriteColors) {
        this.favoriteColors = favoriteColors;
    }

    public String getBudgetRange() {
        return budgetRange;
    }

    public void setBudgetRange(String budgetRange) {
        this.budgetRange = budgetRange;
    }

    public boolean isProfilePublic() {
        return isProfilePublic;
    }

    public void setProfilePublic(boolean profilePublic) {
        isProfilePublic = profilePublic;
    }

    public boolean isAllowNotifications() {
        return allowNotifications;
    }

    public void setAllowNotifications(boolean allowNotifications) {
        this.allowNotifications = allowNotifications;
    }

    // Utility methods

    /**
     * Updates the last login timestamp to current time
     */
    public void updateLastLogin() {
        this.lastLoginAt = Timestamp.now();
    }

    /**
     * Checks if user has premium features
     */
    public boolean isPremiumUser() {
        return "PREMIUM_USER".equals(this.role) || "STYLIST".equals(this.role) || "ADMIN".equals(this.role);
    }

    /**
     * Gets user's full name or email if name not available
     */
    public String getFullNameOrEmail() {
        return displayName != null && !displayName.trim().isEmpty() ? displayName : email;
    }

    @Override
    public String toString() {
        return "User{" +
                "uid='" + uid + '\'' +
                ", email='" + email + '\'' +
                ", displayName='" + displayName + '\'' +
                ", provider='" + provider + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}