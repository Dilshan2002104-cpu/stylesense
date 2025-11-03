package com.stylesense.spring.backend.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;
import com.stylesense.spring.backend.model.UserProfile;

/**
 * Repository for UserProfile entity operations with Firestore
 * Handles CRUD operations for user profiles in the Firestore database
 */
@Repository
@SuppressWarnings("null")
public class UserProfileRepository {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileRepository.class);
    private static final String COLLECTION_NAME = "user_profiles";

    @Autowired
    private Firestore firestore;

    /**
     * Saves a user profile to Firestore
     */
    public UserProfile save(UserProfile userProfile) throws ExecutionException, InterruptedException {
        try {
            // Set timestamps
            Timestamp now = Timestamp.now();
            if (userProfile.getCreatedAt() == null) {
                userProfile.setCreatedAt(now);
            }
            userProfile.setUpdatedAt(now);

            // Save to Firestore
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(userProfile.getUserId());
            ApiFuture<WriteResult> result = docRef.set(userProfile);
            
            // Wait for completion
            WriteResult writeResult = result.get();
            logger.info("UserProfile saved successfully: {} at {}", userProfile.getUserId(), writeResult.getUpdateTime());
            
            return userProfile;

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to save user profile {}: {}", userProfile.getUserId(), e.getMessage());
            throw e;
        }
    }

    /**
     * Finds a user profile by user ID
     */
    public Optional<UserProfile> findByUserId(String userId) throws ExecutionException, InterruptedException {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(userId);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();

            if (document.exists()) {
                UserProfile userProfile = document.toObject(UserProfile.class);
                logger.debug("Found user profile: {}", userId);
                return Optional.of(userProfile);
            } else {
                logger.debug("User profile not found: {}", userId);
                return Optional.empty();
            }

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to find user profile by ID {}: {}", userId, e.getMessage());
            throw e;
        }
    }

    /**
     * Updates specific fields of a user profile
     */
    public UserProfile updateFields(String userId, Map<String, Object> updates) throws ExecutionException, InterruptedException {
        try {
            // Add updated timestamp
            updates.put("updatedAt", Timestamp.now());

            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(userId);
            ApiFuture<WriteResult> result = docRef.update(updates);
            
            WriteResult writeResult = result.get();
            logger.info("UserProfile fields updated successfully: {} at {}", userId, writeResult.getUpdateTime());
            
            // Fetch and return updated profile
            return findByUserId(userId).orElse(null);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to update user profile fields {}: {}", userId, e.getMessage());
            throw e;
        }
    }

    /**
     * Updates style preferences
     */
    public void updateStylePreferences(String userId, Map<String, Object> styleData) throws ExecutionException, InterruptedException {
        Map<String, Object> updates = new HashMap<>();
        
        if (styleData.containsKey("preferredStyles")) {
            updates.put("preferredStyles", styleData.get("preferredStyles"));
        }
        if (styleData.containsKey("favoriteColors")) {
            updates.put("favoriteColors", styleData.get("favoriteColors"));
        }
        if (styleData.containsKey("avoidColors")) {
            updates.put("avoidColors", styleData.get("avoidColors"));
        }
        if (styleData.containsKey("budgetRange")) {
            updates.put("budgetRange", styleData.get("budgetRange"));
        }
        if (styleData.containsKey("preferredBrands")) {
            updates.put("preferredBrands", styleData.get("preferredBrands"));
        }
        
        updateFields(userId, updates);
        logger.debug("Updated style preferences for user: {}", userId);
    }

    /**
     * Updates body measurements and sizing information
     */
    public void updateBodyInfo(String userId, Map<String, Object> bodyData) throws ExecutionException, InterruptedException {
        Map<String, Object> updates = new HashMap<>();
        
        if (bodyData.containsKey("measurements")) {
            updates.put("measurements", bodyData.get("measurements"));
        }
        if (bodyData.containsKey("bodyType")) {
            updates.put("bodyType", bodyData.get("bodyType"));
        }
        if (bodyData.containsKey("clothingSizes")) {
            updates.put("clothingSizes", bodyData.get("clothingSizes"));
        }
        
        updateFields(userId, updates);
        logger.debug("Updated body info for user: {}", userId);
    }

    /**
     * Updates app preferences and settings
     */
    public void updateAppPreferences(String userId, Map<String, Object> appData) throws ExecutionException, InterruptedException {
        Map<String, Object> updates = new HashMap<>();
        
        if (appData.containsKey("language")) {
            updates.put("language", appData.get("language"));
        }
        if (appData.containsKey("currency")) {
            updates.put("currency", appData.get("currency"));
        }
        if (appData.containsKey("pushNotifications")) {
            updates.put("pushNotifications", appData.get("pushNotifications"));
        }
        if (appData.containsKey("emailNotifications")) {
            updates.put("emailNotifications", appData.get("emailNotifications"));
        }
        if (appData.containsKey("privacyLevel")) {
            updates.put("privacyLevel", appData.get("privacyLevel"));
        }
        
        updateFields(userId, updates);
        logger.debug("Updated app preferences for user: {}", userId);
    }

    /**
     * Deletes a user profile
     */
    public void delete(String userId) throws ExecutionException, InterruptedException {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(userId);
            ApiFuture<WriteResult> result = docRef.delete();
            
            WriteResult writeResult = result.get();
            logger.info("UserProfile deleted: {} at {}", userId, writeResult.getUpdateTime());

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to delete user profile {}: {}", userId, e.getMessage());
            throw e;
        }
    }

    /**
     * Checks if a user profile exists
     */
    public boolean existsByUserId(String userId) throws ExecutionException, InterruptedException {
        return findByUserId(userId).isPresent();
    }

    /**
     * Creates a default user profile
     */
    public UserProfile createDefaultProfile(String userId) throws ExecutionException, InterruptedException {
        UserProfile defaultProfile = new UserProfile(userId);
        return save(defaultProfile);
    }
}