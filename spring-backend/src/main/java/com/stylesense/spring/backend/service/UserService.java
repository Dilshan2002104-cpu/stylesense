package com.stylesense.spring.backend.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.firebase.auth.FirebaseAuthException;
import com.stylesense.spring.backend.dto.UserProfileDTO;
import com.stylesense.spring.backend.model.User;
import com.stylesense.spring.backend.model.UserProfile;
import com.stylesense.spring.backend.repository.UserProfileRepository;
import com.stylesense.spring.backend.repository.UserRepository;

/**
 * Service for user management operations
 * Handles user profile updates, retrieval, and management
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private FirebaseAuthService firebaseAuthService;

    /**
     * Gets user by UID
     */
    public Optional<User> getUserByUid(String uid) {
        try {
            return userRepository.findByUid(uid);
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to get user by UID {}: {}", uid, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Gets user by email
     */
    public Optional<User> getUserByEmail(String email) {
        try {
            return userRepository.findByEmail(email);
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to get user by email {}: {}", email, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Gets user profile by user ID
     */
    public Optional<UserProfile> getUserProfile(String userId) {
        try {
            return userProfileRepository.findByUserId(userId);
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to get user profile {}: {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Updates user basic information
     */
    public User updateUserBasicInfo(String uid, UserProfileDTO updateDTO) throws ExecutionException, InterruptedException {
        logger.info("Updating basic info for user: {}", uid);

        Map<String, Object> updates = new HashMap<>();

        if (updateDTO.getDisplayName() != null) {
            updates.put("displayName", updateDTO.getDisplayName());
        }
        if (updateDTO.getPhoneNumber() != null) {
            updates.put("phoneNumber", updateDTO.getPhoneNumber());
        }

        // Update in Firestore
        User updatedUser = userRepository.updateFields(uid, updates);

        // Update in Firebase Auth if display name changed
        if (updateDTO.getDisplayName() != null) {
            try {
                firebaseAuthService.updateUser(uid, updateDTO.getDisplayName(), null);
            } catch (FirebaseAuthException e) {
                logger.warn("Failed to update Firebase Auth user {}: {}", uid, e.getMessage());
            }
        }

        logger.info("User basic info updated successfully: {}", uid);
        return updatedUser;
    }

    /**
     * Updates user profile information
     */
    public UserProfile updateUserProfile(String userId, UserProfileDTO profileDTO) throws ExecutionException, InterruptedException {
        logger.info("Updating profile for user: {}", userId);

        Map<String, Object> updates = new HashMap<>();

        // Personal information
        if (profileDTO.getDateOfBirth() != null) {
            updates.put("dateOfBirth", profileDTO.getDateOfBirth());
        }
        if (profileDTO.getGender() != null) {
            updates.put("gender", profileDTO.getGender());
        }
        if (profileDTO.getLocation() != null) {
            updates.put("location", profileDTO.getLocation());
        }
        if (profileDTO.getTimezone() != null) {
            updates.put("timezone", profileDTO.getTimezone());
        }

        // Style preferences
        if (profileDTO.getPreferredStyles() != null) {
            updates.put("preferredStyles", profileDTO.getPreferredStyles());
        }
        if (profileDTO.getFavoriteColors() != null) {
            updates.put("favoriteColors", profileDTO.getFavoriteColors());
        }
        if (profileDTO.getAvoidColors() != null) {
            updates.put("avoidColors", profileDTO.getAvoidColors());
        }
        if (profileDTO.getBudgetRange() != null) {
            updates.put("budgetRange", profileDTO.getBudgetRange());
        }
        if (profileDTO.getPreferredBrands() != null) {
            updates.put("preferredBrands", profileDTO.getPreferredBrands());
        }
        if (profileDTO.getOccasionTypes() != null) {
            updates.put("occasionTypes", profileDTO.getOccasionTypes());
        }

        // Body measurements
        if (profileDTO.getMeasurements() != null) {
            updates.put("measurements", profileDTO.getMeasurements());
        }
        if (profileDTO.getBodyType() != null) {
            updates.put("bodyType", profileDTO.getBodyType());
        }
        if (profileDTO.getClothingSizes() != null) {
            updates.put("clothingSizes", profileDTO.getClothingSizes());
        }

        // App preferences
        if (profileDTO.getLanguage() != null) {
            updates.put("language", profileDTO.getLanguage());
        }
        if (profileDTO.getCurrency() != null) {
            updates.put("currency", profileDTO.getCurrency());
        }
        if (profileDTO.getPushNotifications() != null) {
            updates.put("pushNotifications", profileDTO.getPushNotifications());
        }
        if (profileDTO.getEmailNotifications() != null) {
            updates.put("emailNotifications", profileDTO.getEmailNotifications());
        }
        if (profileDTO.getShareDataForRecommendations() != null) {
            updates.put("shareDataForRecommendations", profileDTO.getShareDataForRecommendations());
        }
        if (profileDTO.getPrivacyLevel() != null) {
            updates.put("privacyLevel", profileDTO.getPrivacyLevel());
        }
        if (profileDTO.getSustainabilityImportant() != null) {
            updates.put("sustainabilityImportant", profileDTO.getSustainabilityImportant());
        }

        // Style goals
        if (profileDTO.getStyleGoals() != null) {
            updates.put("styleGoals", profileDTO.getStyleGoals());
        }
        if (profileDTO.getBodyConfidenceAreas() != null) {
            updates.put("bodyConfidenceAreas", profileDTO.getBodyConfidenceAreas());
        }
        if (profileDTO.getLifestyleType() != null) {
            updates.put("lifestyleType", profileDTO.getLifestyleType());
        }

        UserProfile updatedProfile = userProfileRepository.updateFields(userId, updates);
        logger.info("User profile updated successfully: {}", userId);
        
        return updatedProfile;
    }

    /**
     * Updates user style preferences only
     */
    public void updateStylePreferences(String userId, List<String> preferredStyles, 
                                     List<String> favoriteColors, String budgetRange) throws ExecutionException, InterruptedException {
        logger.info("Updating style preferences for user: {}", userId);

        Map<String, Object> styleData = new HashMap<>();
        if (preferredStyles != null) {
            styleData.put("preferredStyles", preferredStyles);
        }
        if (favoriteColors != null) {
            styleData.put("favoriteColors", favoriteColors);
        }
        if (budgetRange != null) {
            styleData.put("budgetRange", budgetRange);
        }

        userProfileRepository.updateStylePreferences(userId, styleData);
        
        // Also update quick access preferences in User entity
        userRepository.updatePreferences(userId, preferredStyles, favoriteColors, budgetRange);
        
        logger.info("Style preferences updated successfully: {}", userId);
    }

    /**
     * Updates user notification preferences
     */
    public void updateNotificationPreferences(String userId, boolean pushNotifications, 
                                            boolean emailNotifications) throws ExecutionException, InterruptedException {
        logger.info("Updating notification preferences for user: {}", userId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("pushNotifications", pushNotifications);
        updates.put("emailNotifications", emailNotifications);

        userProfileRepository.updateFields(userId, updates);

        // Also update in User entity
        Map<String, Object> userUpdates = new HashMap<>();
        userUpdates.put("allowNotifications", pushNotifications);
        userRepository.updateFields(userId, userUpdates);

        logger.info("Notification preferences updated successfully: {}", userId);
    }

    /**
     * Updates user privacy settings
     */
    public void updatePrivacySettings(String userId, String privacyLevel, 
                                    boolean shareDataForRecommendations) throws ExecutionException, InterruptedException {
        logger.info("Updating privacy settings for user: {}", userId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("privacyLevel", privacyLevel);
        updates.put("shareDataForRecommendations", shareDataForRecommendations);

        userProfileRepository.updateFields(userId, updates);

        // Update profile visibility in User entity
        Map<String, Object> userUpdates = new HashMap<>();
        userUpdates.put("isProfilePublic", "PUBLIC".equals(privacyLevel));
        userRepository.updateFields(userId, userUpdates);

        logger.info("Privacy settings updated successfully: {}", userId);
    }

    /**
     * Updates user photo/avatar
     */
    public User updateUserPhoto(String uid, String photoURL) throws ExecutionException, InterruptedException {
        logger.info("Updating photo for user: {}", uid);

        Map<String, Object> updates = new HashMap<>();
        updates.put("photoURL", photoURL);

        User updatedUser = userRepository.updateFields(uid, updates);

        // Update in Firebase Auth
        try {
            firebaseAuthService.updateUser(uid, null, photoURL);
        } catch (FirebaseAuthException e) {
            logger.warn("Failed to update Firebase Auth photo for user {}: {}", uid, e.getMessage());
        }

        logger.info("User photo updated successfully: {}", uid);
        return updatedUser;
    }

    /**
     * Gets users by role with pagination
     */
    public List<User> getUsersByRole(String role) {
        try {
            return userRepository.findByRole(role);
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to get users by role {}: {}", role, e.getMessage());
            return List.of();
        }
    }

    /**
     * Searches users by display name
     */
    public List<User> searchUsersByName(String searchTerm, int limit) {
        try {
            return userRepository.searchByDisplayName(searchTerm, limit);
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to search users by name {}: {}", searchTerm, e.getMessage());
            return List.of();
        }
    }

    /**
     * Gets active users with pagination
     */
    public List<User> getActiveUsers(int limit, String lastUserId) {
        try {
            return userRepository.findActiveUsers(limit, lastUserId);
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to get active users: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Gets total count of active users
     */
    public long getActiveUserCount() {
        try {
            return userRepository.countActiveUsers();
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to get active user count: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * Checks if user profile is complete
     */
    public boolean isProfileComplete(String userId) {
        Optional<UserProfile> profileOpt = getUserProfile(userId);
        return profileOpt.map(UserProfile::isProfileComplete).orElse(false);
    }

    /**
     * Upgrades user to premium
     */
    public void upgradeUserToPremium(String uid) throws ExecutionException, InterruptedException, FirebaseAuthException {
        logger.info("Upgrading user to premium: {}", uid);

        // Update role in database
        Map<String, Object> updates = new HashMap<>();
        updates.put("role", "PREMIUM_USER");
        userRepository.updateFields(uid, updates);

        // Update Firebase custom claims
        firebaseAuthService.setUserRole(uid, "PREMIUM_USER");

        logger.info("User upgraded to premium successfully: {}", uid);
    }

    /**
     * Deactivates user account
     */
    public void deactivateUser(String uid) throws ExecutionException, InterruptedException, FirebaseAuthException {
        logger.info("Deactivating user: {}", uid);

        // Soft delete in database
        userRepository.softDelete(uid);

        // Disable in Firebase
        firebaseAuthService.disableUser(uid);

        logger.info("User deactivated successfully: {}", uid);
    }

    /**
     * Reactivates user account
     */
    public void reactivateUser(String uid) throws ExecutionException, InterruptedException, FirebaseAuthException {
        logger.info("Reactivating user: {}", uid);

        // Reactivate in database
        Map<String, Object> updates = new HashMap<>();
        updates.put("isActive", true);
        userRepository.updateFields(uid, updates);

        // Enable in Firebase
        firebaseAuthService.enableUser(uid);

        logger.info("User reactivated successfully: {}", uid);
    }

    /**
     * Permanently deletes user account and all related data
     */
    public void permanentlyDeleteUser(String uid) throws ExecutionException, InterruptedException, FirebaseAuthException {
        logger.warn("Permanently deleting user: {}", uid);

        // Delete user profile
        userProfileRepository.delete(uid);

        // Delete user
        userRepository.delete(uid);

        // Delete from Firebase
        firebaseAuthService.deleteUser(uid);

        logger.warn("User permanently deleted: {}", uid);
    }
}