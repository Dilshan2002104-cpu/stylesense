package com.stylesense.spring.backend.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Size;

/**
 * DTO for user profile update requests
 */
public class UserProfileDTO {

    @Size(min = 2, max = 50, message = "Display name must be between 2 and 50 characters")
    private String displayName;

    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String location;
    private String timezone;

    // Style preferences
    private List<String> preferredStyles;
    private List<String> favoriteColors;
    private List<String> avoidColors;
    private String budgetRange;
    private List<String> preferredBrands;
    private List<String> occasionTypes;

    // Body measurements
    private Map<String, String> measurements;
    private String bodyType;
    private Map<String, String> clothingSizes;

    // App preferences
    private String language;
    private String currency;
    
    @JsonProperty("pushNotifications")
    private Boolean pushNotifications;
    
    @JsonProperty("emailNotifications")
    private Boolean emailNotifications;
    
    @JsonProperty("shareDataForRecommendations")
    private Boolean shareDataForRecommendations;
    
    private String privacyLevel;
    
    @JsonProperty("sustainabilityImportant")
    private Boolean sustainabilityImportant;

    // Style goals
    private List<String> styleGoals;
    private List<String> bodyConfidenceAreas;
    private String lifestyleType;

    // Default constructor
    public UserProfileDTO() {}

    // Getters and Setters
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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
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

    public List<String> getAvoidColors() {
        return avoidColors;
    }

    public void setAvoidColors(List<String> avoidColors) {
        this.avoidColors = avoidColors;
    }

    public String getBudgetRange() {
        return budgetRange;
    }

    public void setBudgetRange(String budgetRange) {
        this.budgetRange = budgetRange;
    }

    public List<String> getPreferredBrands() {
        return preferredBrands;
    }

    public void setPreferredBrands(List<String> preferredBrands) {
        this.preferredBrands = preferredBrands;
    }

    public List<String> getOccasionTypes() {
        return occasionTypes;
    }

    public void setOccasionTypes(List<String> occasionTypes) {
        this.occasionTypes = occasionTypes;
    }

    public Map<String, String> getMeasurements() {
        return measurements;
    }

    public void setMeasurements(Map<String, String> measurements) {
        this.measurements = measurements;
    }

    public String getBodyType() {
        return bodyType;
    }

    public void setBodyType(String bodyType) {
        this.bodyType = bodyType;
    }

    public Map<String, String> getClothingSizes() {
        return clothingSizes;
    }

    public void setClothingSizes(Map<String, String> clothingSizes) {
        this.clothingSizes = clothingSizes;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Boolean getPushNotifications() {
        return pushNotifications;
    }

    public void setPushNotifications(Boolean pushNotifications) {
        this.pushNotifications = pushNotifications;
    }

    public Boolean getEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(Boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public Boolean getShareDataForRecommendations() {
        return shareDataForRecommendations;
    }

    public void setShareDataForRecommendations(Boolean shareDataForRecommendations) {
        this.shareDataForRecommendations = shareDataForRecommendations;
    }

    public String getPrivacyLevel() {
        return privacyLevel;
    }

    public void setPrivacyLevel(String privacyLevel) {
        this.privacyLevel = privacyLevel;
    }

    public Boolean getSustainabilityImportant() {
        return sustainabilityImportant;
    }

    public void setSustainabilityImportant(Boolean sustainabilityImportant) {
        this.sustainabilityImportant = sustainabilityImportant;
    }

    public List<String> getStyleGoals() {
        return styleGoals;
    }

    public void setStyleGoals(List<String> styleGoals) {
        this.styleGoals = styleGoals;
    }

    public List<String> getBodyConfidenceAreas() {
        return bodyConfidenceAreas;
    }

    public void setBodyConfidenceAreas(List<String> bodyConfidenceAreas) {
        this.bodyConfidenceAreas = bodyConfidenceAreas;
    }

    public String getLifestyleType() {
        return lifestyleType;
    }

    public void setLifestyleType(String lifestyleType) {
        this.lifestyleType = lifestyleType;
    }

    @Override
    public String toString() {
        return "UserProfileDTO{" +
                "displayName='" + displayName + '\'' +
                ", gender='" + gender + '\'' +
                ", location='" + location + '\'' +
                ", preferredStyles=" + preferredStyles +
                ", budgetRange='" + budgetRange + '\'' +
                '}';
    }
}