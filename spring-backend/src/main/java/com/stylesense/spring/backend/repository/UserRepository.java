package com.stylesense.spring.backend.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.stylesense.spring.backend.model.User;

/**
 * Repository for User entity operations with Firestore
 * Handles CRUD operations for users in the Firestore database
 */
@Repository
@SuppressWarnings("null")
public class UserRepository {

    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
    private static final String COLLECTION_NAME = "users";

    @Autowired
    private Firestore firestore;

    /**
     * Saves a user to Firestore
     */
    public User save(User user) throws ExecutionException, InterruptedException {
        try {
            // Set timestamps
            Timestamp now = Timestamp.now();
            if (user.getCreatedAt() == null) {
                user.setCreatedAt(now);
            }
            user.setUpdatedAt(now);

            // Save to Firestore
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(user.getUid());
            ApiFuture<WriteResult> result = docRef.set(user);
            
            // Wait for completion
            WriteResult writeResult = result.get();
            logger.info("User saved successfully: {} at {}", user.getUid(), writeResult.getUpdateTime());
            
            return user;

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to save user {}: {}", user.getUid(), e.getMessage());
            throw e;
        }
    }

    /**
     * Finds a user by UID
     */
    public Optional<User> findByUid(String uid) throws ExecutionException, InterruptedException {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(uid);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();

            if (document.exists()) {
                User user = document.toObject(User.class);
                logger.debug("Found user: {}", uid);
                return Optional.of(user);
            } else {
                logger.debug("User not found: {}", uid);
                return Optional.empty();
            }

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to find user by UID {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Finds a user by email
     */
    public Optional<User> findByEmail(String email) throws ExecutionException, InterruptedException {
        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("email", email)
                    .limit(1)
                    .get();

            QuerySnapshot querySnapshot = future.get();
            
            if (!querySnapshot.isEmpty()) {
                DocumentSnapshot document = querySnapshot.getDocuments().get(0);
                User user = document.toObject(User.class);
                logger.debug("Found user by email: {}", email);
                return Optional.of(user);
            } else {
                logger.debug("User not found by email: {}", email);
                return Optional.empty();
            }

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to find user by email {}: {}", email, e.getMessage());
            throw e;
        }
    }

    /**
     * Updates specific fields of a user
     */
    public User updateFields(String uid, Map<String, Object> updates) throws ExecutionException, InterruptedException {
        try {
            // Add updated timestamp
            updates.put("updatedAt", Timestamp.now());

            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(uid);
            ApiFuture<WriteResult> result = docRef.update(updates);
            
            WriteResult writeResult = result.get();
            logger.info("User fields updated successfully: {} at {}", uid, writeResult.getUpdateTime());
            
            // Fetch and return updated user
            return findByUid(uid).orElse(null);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to update user fields {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Updates user's last login timestamp
     */
    public void updateLastLogin(String uid) throws ExecutionException, InterruptedException {
        Map<String, Object> updates = new HashMap<>();
        updates.put("lastLoginAt", Timestamp.now());
        updates.put("updatedAt", Timestamp.now());
        
        updateFields(uid, updates);
        logger.debug("Updated last login for user: {}", uid);
    }

    /**
     * Soft deletes a user by setting isActive to false
     */
    public void softDelete(String uid) throws ExecutionException, InterruptedException {
        Map<String, Object> updates = new HashMap<>();
        updates.put("isActive", false);
        updates.put("updatedAt", Timestamp.now());
        
        updateFields(uid, updates);
        logger.info("User soft deleted: {}", uid);
    }

    /**
     * Permanently deletes a user from Firestore
     */
    public void delete(String uid) throws ExecutionException, InterruptedException {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(uid);
            ApiFuture<WriteResult> result = docRef.delete();
            
            WriteResult writeResult = result.get();
            logger.info("User permanently deleted: {} at {}", uid, writeResult.getUpdateTime());

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to delete user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Checks if a user exists by UID
     */
    public boolean existsByUid(String uid) throws ExecutionException, InterruptedException {
        return findByUid(uid).isPresent();
    }

    /**
     * Checks if a user exists by email
     */
    public boolean existsByEmail(String email) throws ExecutionException, InterruptedException {
        return findByEmail(email).isPresent();
    }

    /**
     * Finds all active users with pagination
     */
    public List<User> findActiveUsers(int limit, String lastUserId) throws ExecutionException, InterruptedException {
        try {
            Query query = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("isActive", true)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(limit);

            // Add cursor for pagination if provided
            if (lastUserId != null && !lastUserId.isEmpty()) {
                DocumentSnapshot lastDoc = firestore.collection(COLLECTION_NAME)
                        .document(lastUserId)
                        .get()
                        .get();
                query = query.startAfter(lastDoc);
            }

            ApiFuture<QuerySnapshot> future = query.get();
            QuerySnapshot querySnapshot = future.get();

            List<User> users = new ArrayList<>();
            for (QueryDocumentSnapshot document : querySnapshot) {
                users.add(document.toObject(User.class));
            }

            logger.debug("Found {} active users", users.size());
            return users;

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to find active users: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Finds users by role
     */
    public List<User> findByRole(String role) throws ExecutionException, InterruptedException {
        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("role", role)
                    .whereEqualTo("isActive", true)
                    .get();

            QuerySnapshot querySnapshot = future.get();
            
            List<User> users = new ArrayList<>();
            for (QueryDocumentSnapshot document : querySnapshot) {
                users.add(document.toObject(User.class));
            }

            logger.debug("Found {} users with role: {}", users.size(), role);
            return users;

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to find users by role {}: {}", role, e.getMessage());
            throw e;
        }
    }

    /**
     * Searches users by display name (partial match)
     */
    public List<User> searchByDisplayName(String searchTerm, int limit) throws ExecutionException, InterruptedException {
        try {
            // Note: Firestore doesn't support full-text search, so this is a prefix search
            String searchEnd = searchTerm + "\uf8ff";
            
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereGreaterThanOrEqualTo("displayName", searchTerm)
                    .whereLessThan("displayName", searchEnd)
                    .whereEqualTo("isActive", true)
                    .limit(limit)
                    .get();

            QuerySnapshot querySnapshot = future.get();
            
            List<User> users = new ArrayList<>();
            for (QueryDocumentSnapshot document : querySnapshot) {
                users.add(document.toObject(User.class));
            }

            logger.debug("Found {} users matching display name: {}", users.size(), searchTerm);
            return users;

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to search users by display name {}: {}", searchTerm, e.getMessage());
            throw e;
        }
    }

    /**
     * Counts total number of active users
     */
    public long countActiveUsers() throws ExecutionException, InterruptedException {
        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("isActive", true)
                    .get();

            QuerySnapshot querySnapshot = future.get();
            long count = querySnapshot.size();
            
            logger.debug("Total active users count: {}", count);
            return count;

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to count active users: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Updates user profile preferences
     */
    public void updatePreferences(String uid, List<String> preferredStyles, 
                                List<String> favoriteColors, String budgetRange) 
            throws ExecutionException, InterruptedException {
        
        Map<String, Object> updates = new HashMap<>();
        if (preferredStyles != null) {
            updates.put("preferredStyles", preferredStyles);
        }
        if (favoriteColors != null) {
            updates.put("favoriteColors", favoriteColors);
        }
        if (budgetRange != null) {
            updates.put("budgetRange", budgetRange);
        }
        
        updateFields(uid, updates);
        logger.debug("Updated preferences for user: {}", uid);
    }

    /**
     * Batch operation to update multiple users
     */
    public void batchUpdate(Map<String, Map<String, Object>> userUpdates) throws ExecutionException, InterruptedException {
        try {
            // Note: For large batch operations, consider using Firestore batch writes
            for (Map.Entry<String, Map<String, Object>> entry : userUpdates.entrySet()) {
                updateFields(entry.getKey(), entry.getValue());
            }
            
            logger.info("Batch updated {} users", userUpdates.size());

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to perform batch update: {}", e.getMessage());
            throw e;
        }
    }
}