package com.stylesense.spring.backend.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.ServerTimestamp;

/**
 * UserProfile entity for extended user information beyond basic authentication
 * This contains style preferences, measurements, and detailed profile data
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfile {

    @DocumentId
    private String userId; // Reference to User.uid

    // Personal Information
    private LocalDate dateOfBirth;
    private String gender; // MALE, FEMALE, NON_BINARY, PREFER_NOT_TO_SAY
    private String location; // City, Country
    private String timezone;

    // Body measurements for fit recommendations
    private Map<String, String> measurements; // chest, waist, hips, height, weight
    private String bodyType; // PEAR, APPLE, HOURGLASS, RECTANGLE, INVERTED_TRIANGLE
    private Map<String, String> clothingSizes; // top, bottom, dress, shoe sizes

    // Style Preferences
    private List<String> preferredStyles; // casual, formal, bohemian, minimalist, etc.
    private List<String> favoriteColors;
    private List<String> avoidColors;
    private String budgetRange; // LOW, MEDIUM, HIGH, LUXURY
    private List<String> preferredBrands;
    private List<String> occasionTypes; // work, casual, party, formal, travel

    // Shopping Preferences
    private String currency = "USD";
    private boolean sustainabilityImportant = false;
    private List<String> shoppingPreferences; // online, in-store, both
    private Map<String, Object> deliveryPreferences;

    // App Preferences
    private String language = "en";
    private boolean pushNotifications = true;
    private boolean emailNotifications = true;
    private boolean shareDataForRecommendations = true;
    private String privacyLevel = "PUBLIC"; // PUBLIC, FRIENDS, PRIVATE

    // Style Goals and Challenges
    private List<String> styleGoals; // lose_weight, gain_confidence, professional_look, etc.
    private List<String> bodyConfidenceAreas; // areas user wants to highlight/minimize
    private String lifestyleType; // active, professional, casual, social

    @ServerTimestamp
    private Timestamp createdAt;

    @ServerTimestamp
    private Timestamp updatedAt;

    // Default constructor
    public UserProfile() {}

    // Constructor with user ID
    public UserProfile(String userId) {
        this.userId = userId;
        this.currency = "USD";
        this.language = "en";
        this.pushNotifications = true;
        this.emailNotifications = true;
        this.shareDataForRecommendations = true;
        this.privacyLevel = "PUBLIC";
    }

    // Getters and Setters

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public boolean isSustainabilityImportant() {
        return sustainabilityImportant;
    }

    public void setSustainabilityImportant(boolean sustainabilityImportant) {
        this.sustainabilityImportant = sustainabilityImportant;
    }

    public List<String> getShoppingPreferences() {
        return shoppingPreferences;
    }

    public void setShoppingPreferences(List<String> shoppingPreferences) {
        this.shoppingPreferences = shoppingPreferences;
    }

    public Map<String, Object> getDeliveryPreferences() {
        return deliveryPreferences;
    }

    public void setDeliveryPreferences(Map<String, Object> deliveryPreferences) {
        this.deliveryPreferences = deliveryPreferences;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public boolean isPushNotifications() {
        return pushNotifications;
    }

    public void setPushNotifications(boolean pushNotifications) {
        this.pushNotifications = pushNotifications;
    }

    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public boolean isShareDataForRecommendations() {
        return shareDataForRecommendations;
    }

    public void setShareDataForRecommendations(boolean shareDataForRecommendations) {
        this.shareDataForRecommendations = shareDataForRecommendations;
    }

    public String getPrivacyLevel() {
        return privacyLevel;
    }

    public void setPrivacyLevel(String privacyLevel) {
        this.privacyLevel = privacyLevel;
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

    // Utility methods

    /**
     * Calculates user's age from date of birth
     */
    public Integer getAge() {
        if (dateOfBirth == null) return null;
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    /**
     * Checks if profile is complete enough for recommendations
     */
    public boolean isProfileComplete() {
        return dateOfBirth != null && 
               gender != null && 
               preferredStyles != null && !preferredStyles.isEmpty() &&
               favoriteColors != null && !favoriteColors.isEmpty() &&
               budgetRange != null;
    }

    /**
     * Gets the user's primary style preference
     */
    public String getPrimaryStyle() {
        return preferredStyles != null && !preferredStyles.isEmpty() ? 
               preferredStyles.get(0) : "casual";
    }

    @Override
    public String toString() {
        return "UserProfile{" +
                "userId='" + userId + '\'' +
                ", gender='" + gender + '\'' +
                ", bodyType='" + bodyType + '\'' +
                ", budgetRange='" + budgetRange + '\'' +
                ", preferredStyles=" + preferredStyles +
                '}';
    }
}