package com.stylesense.spring.backend.service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import com.stylesense.spring.backend.model.User;

/**
 * Service for Firebase Authentication operations
 * Handles token validation, user creation, and Firebase user management
 */
@Service
public class FirebaseAuthService {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseAuthService.class);

    @Autowired
    private FirebaseAuth firebaseAuth;

    /**
     * Validates Firebase JWT token and returns user information
     */
    public FirebaseToken validateToken(String idToken) throws FirebaseAuthException {
        if (idToken == null || idToken.trim().isEmpty()) {
            throw new IllegalArgumentException("ID token cannot be null or empty");
        }

        try {
            // Remove "Bearer " prefix if present
            if (idToken.startsWith("Bearer ")) {
                idToken = idToken.substring(7);
            }

            // Verify the token with Firebase
            FirebaseToken decodedToken = firebaseAuth.verifyIdToken(idToken);
            logger.info("Successfully validated token for user: {}", decodedToken.getUid());
            return decodedToken;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to validate Firebase token: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error during token validation: {}", e.getMessage());
            throw new RuntimeException("Token validation failed", e);
        }
    }

    /**
     * Creates a new Firebase user with email and password
     */
    public UserRecord createUserWithEmailAndPassword(String email, String password, String displayName) 
            throws FirebaseAuthException {
        
        try {
            UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                    .setEmail(email)
                    .setPassword(password)
                    .setDisplayName(displayName)
                    .setEmailVerified(false);

            UserRecord userRecord = firebaseAuth.createUser(request);
            logger.info("Successfully created Firebase user: {}", userRecord.getUid());
            
            return userRecord;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to create Firebase user: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Gets Firebase user by UID
     */
    public UserRecord getUserByUid(String uid) throws FirebaseAuthException {
        try {
            UserRecord userRecord = firebaseAuth.getUser(uid);
            logger.debug("Retrieved Firebase user: {}", uid);
            return userRecord;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to get Firebase user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Gets Firebase user by email
     */
    public UserRecord getUserByEmail(String email) throws FirebaseAuthException {
        try {
            UserRecord userRecord = firebaseAuth.getUserByEmail(email);
            logger.debug("Retrieved Firebase user by email: {}", email);
            return userRecord;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to get Firebase user by email {}: {}", email, e.getMessage());
            throw e;
        }
    }

    /**
     * Updates Firebase user information
     */
    public UserRecord updateUser(String uid, String displayName, String photoURL) throws FirebaseAuthException {
        try {
            UserRecord.UpdateRequest request = new UserRecord.UpdateRequest(uid);
            
            if (displayName != null) {
                request.setDisplayName(displayName);
            }
            
            if (photoURL != null) {
                request.setPhotoUrl(photoURL);
            }

            UserRecord userRecord = firebaseAuth.updateUser(request);
            logger.info("Successfully updated Firebase user: {}", uid);
            
            return userRecord;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to update Firebase user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Sets custom claims for a user (roles, permissions)
     */
    public void setCustomClaims(String uid, Map<String, Object> claims) throws FirebaseAuthException {
        try {
            firebaseAuth.setCustomUserClaims(uid, claims);
            logger.info("Successfully set custom claims for user: {}", uid);

        } catch (FirebaseAuthException e) {
            logger.error("Failed to set custom claims for user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Sets user role as custom claim
     */
    public void setUserRole(String uid, String role) throws FirebaseAuthException {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("premium", "PREMIUM_USER".equals(role) || "STYLIST".equals(role) || "ADMIN".equals(role));
        
        setCustomClaims(uid, claims);
    }

    /**
     * Disables a Firebase user account
     */
    public void disableUser(String uid) throws FirebaseAuthException {
        try {
            UserRecord.UpdateRequest request = new UserRecord.UpdateRequest(uid)
                    .setDisabled(true);
            
            firebaseAuth.updateUser(request);
            logger.info("Successfully disabled Firebase user: {}", uid);

        } catch (FirebaseAuthException e) {
            logger.error("Failed to disable Firebase user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Enables a Firebase user account
     */
    public void enableUser(String uid) throws FirebaseAuthException {
        try {
            UserRecord.UpdateRequest request = new UserRecord.UpdateRequest(uid)
                    .setDisabled(false);
            
            firebaseAuth.updateUser(request);
            logger.info("Successfully enabled Firebase user: {}", uid);

        } catch (FirebaseAuthException e) {
            logger.error("Failed to enable Firebase user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Deletes a Firebase user account
     */
    public void deleteUser(String uid) throws FirebaseAuthException {
        try {
            firebaseAuth.deleteUser(uid);
            logger.info("Successfully deleted Firebase user: {}", uid);

        } catch (FirebaseAuthException e) {
            logger.error("Failed to delete Firebase user {}: {}", uid, e.getMessage());
            throw e;
        }
    }

    /**
     * Generates a password reset link for the user
     */
    public String generatePasswordResetLink(String email) throws FirebaseAuthException {
        try {
            String resetLink = firebaseAuth.generatePasswordResetLink(email);
            logger.info("Successfully generated password reset link for: {}", email);
            return resetLink;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to generate password reset link for {}: {}", email, e.getMessage());
            throw e;
        }
    }

    /**
     * Generates an email verification link for the user
     */
    public String generateEmailVerificationLink(String email) throws FirebaseAuthException {
        try {
            String verificationLink = firebaseAuth.generateEmailVerificationLink(email);
            logger.info("Successfully generated email verification link for: {}", email);
            return verificationLink;

        } catch (FirebaseAuthException e) {
            logger.error("Failed to generate email verification link for {}: {}", email, e.getMessage());
            throw e;
        }
    }

    /**
     * Converts Firebase UserRecord to our User model
     */
    public User convertFirebaseUserToUser(UserRecord firebaseUser) {
        User user = new User();
        user.setUid(firebaseUser.getUid());
        user.setEmail(firebaseUser.getEmail());
        user.setDisplayName(firebaseUser.getDisplayName());
        user.setPhotoURL(firebaseUser.getPhotoUrl());
        user.setPhoneNumber(firebaseUser.getPhoneNumber());
        user.setEmailVerified(firebaseUser.isEmailVerified());
        user.setActive(!firebaseUser.isDisabled());
        
        // Determine provider
        if (firebaseUser.getProviderData().length > 0) {
            user.setProvider(firebaseUser.getProviderData()[0].getProviderId());
        } else {
            user.setProvider("email");
        }

        // Set role from custom claims
        Map<String, Object> customClaims = firebaseUser.getCustomClaims();
        if (customClaims.containsKey("role")) {
            user.setRole((String) customClaims.get("role"));
        } else {
            user.setRole("USER");
        }

        return user;
    }

    /**
     * Extracts user UID from Firebase token
     */
    public String extractUidFromToken(String idToken) throws FirebaseAuthException {
        FirebaseToken decodedToken = validateToken(idToken);
        return decodedToken.getUid();
    }

    /**
     * Checks if a user exists in Firebase by email
     */
    public boolean userExistsByEmail(String email) {
        try {
            getUserByEmail(email);
            return true;
        } catch (FirebaseAuthException e) {
            return false;
        }
    }

    /**
     * Checks if a user exists in Firebase by UID
     */
    public boolean userExistsByUid(String uid) {
        try {
            getUserByUid(uid);
            return true;
        } catch (FirebaseAuthException e) {
            return false;
        }
    }

    /**
     * Validates token and returns user UID if valid
     */
    public String validateTokenAndGetUid(String idToken) {
        try {
            FirebaseToken decodedToken = validateToken(idToken);
            return decodedToken.getUid();
        } catch (FirebaseAuthException e) {
            logger.warn("Invalid token provided: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Gets custom claims for a Firebase user
     */
    public Map<String, Object> getCustomClaims(String uid) throws FirebaseAuthException {
        try {
            UserRecord userRecord = firebaseAuth.getUser(uid);
            return userRecord.getCustomClaims();
        } catch (FirebaseAuthException e) {
            logger.error("Failed to get custom claims for user {}: {}", uid, e.getMessage());
            throw e;
        }
    }
}