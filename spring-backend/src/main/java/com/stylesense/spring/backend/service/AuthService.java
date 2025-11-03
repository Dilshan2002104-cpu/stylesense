package com.stylesense.spring.backend.service;

import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import com.stylesense.spring.backend.dto.AuthResponseDTO;
import com.stylesense.spring.backend.dto.UserRegistrationDTO;
import com.stylesense.spring.backend.model.User;
import com.stylesense.spring.backend.model.UserProfile;
import com.stylesense.spring.backend.repository.UserProfileRepository;
import com.stylesense.spring.backend.repository.UserRepository;

/**
 * Service for authentication operations
 * Handles user registration, login, and authentication-related business logic
 */
@Service
@SuppressWarnings({"unused", "RedundantCatch"})
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private FirebaseAuthService firebaseAuthService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    /**
     * Registers a new user with email and password
     */
    public AuthResponseDTO registerUser(UserRegistrationDTO registrationDTO) {
        try {
            logger.info("Starting user registration for email: {}", registrationDTO.getEmail());

            // Check if user already exists in Firestore
            if (userRepository.existsByEmail(registrationDTO.getEmail())) {
                logger.warn("Registration failed - user already exists: {}", registrationDTO.getEmail());
                return AuthResponseDTO.error("User with this email already exists");
            }

            // Create user in Firebase Auth
            UserRecord firebaseUser = firebaseAuthService.createUserWithEmailAndPassword(
                    registrationDTO.getEmail(),
                    registrationDTO.getPassword(),
                    registrationDTO.getDisplayName()
            );

            // Convert Firebase user to our User model
            User user = firebaseAuthService.convertFirebaseUserToUser(firebaseUser);
            
            // Set additional fields from registration
            user.setPhoneNumber(registrationDTO.getPhoneNumber());
            user.setAllowNotifications(registrationDTO.isAllowMarketing());

            // Save user to Firestore
            user = userRepository.save(user);

            // Create default user profile
            @SuppressWarnings("unused")
            UserProfile userProfile = userProfileRepository.createDefaultProfile(user.getUid());

            // Set user role in Firebase custom claims
            firebaseAuthService.setUserRole(user.getUid(), "USER");

            // Generate email verification link (optional)
            try {
                @SuppressWarnings("unused")
                String verificationLink = firebaseAuthService.generateEmailVerificationLink(user.getEmail());
                logger.info("Email verification link generated for: {}", user.getEmail());
                // TODO: Send verification email
            } catch (FirebaseAuthException e) {
                logger.warn("Failed to generate email verification link: {}", e.getMessage());
            }

            logger.info("User registration completed successfully: {}", user.getUid());

            // Create response
            AuthResponseDTO.UserDataDTO userData = new AuthResponseDTO.UserDataDTO(
                    user.getUid(),
                    user.getEmail(),
                    user.getDisplayName(),
                    user.getRole()
            );
            userData.setEmailVerified(user.isEmailVerified());
            userData.setPremium(user.isPremiumUser());

            return AuthResponseDTO.success(
                    "User registered successfully. Please check your email for verification.",
                    userData,
                    null // No token returned for registration, user needs to login
            );

        } catch (FirebaseAuthException e) {
            logger.error("Firebase registration failed for {}: {}", registrationDTO.getEmail(), e.getMessage());
            return AuthResponseDTO.error("Registration failed: " + e.getMessage());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Database operation failed during registration for {}: {}", registrationDTO.getEmail(), e.getMessage());
            return AuthResponseDTO.error("Registration failed due to database error");
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument during registration for {}: {}", registrationDTO.getEmail(), e.getMessage());
            return AuthResponseDTO.error("Registration failed due to invalid input");
        }
    }

    /**
     * Validates user authentication token and returns user info
     */
    public AuthResponseDTO validateToken(String idToken) {
        try {
            logger.debug("Validating authentication token");

            // Validate token with Firebase
            String uid = firebaseAuthService.extractUidFromToken(idToken);

            // Get user from Firestore
            User user = userRepository.findByUid(uid).orElse(null);
            if (user == null) {
                logger.warn("User not found in database for UID: {}", uid);
                return AuthResponseDTO.error("User not found");
            }

            // Check if user is active
            if (!user.isActive()) {
                logger.warn("Inactive user attempted login: {}", uid);
                return AuthResponseDTO.error("User account is deactivated");
            }

            // Update last login timestamp
            userRepository.updateLastLogin(uid);

            // Create response
            AuthResponseDTO.UserDataDTO userData = new AuthResponseDTO.UserDataDTO(
                    user.getUid(),
                    user.getEmail(),
                    user.getDisplayName(),
                    user.getRole()
            );
            userData.setEmailVerified(user.isEmailVerified());
            userData.setPremium(user.isPremiumUser());
            userData.setPhotoURL(user.getPhotoURL());

            logger.debug("Token validation successful for user: {}", uid);
            return AuthResponseDTO.success(
                    "Authentication successful",
                    userData,
                    idToken
            );

        } catch (FirebaseAuthException e) {
            logger.warn("Token validation failed: {}", e.getMessage());
            return AuthResponseDTO.error("Invalid or expired token");
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Database error during token validation: {}", e.getMessage());
            return AuthResponseDTO.error("Authentication failed due to database error");
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument during token validation: {}", e.getMessage());
            return AuthResponseDTO.error("Authentication failed due to invalid token");
        }
    }

    /**
     * Handles social login (Google, Facebook, etc.)
     */
    public AuthResponseDTO socialLogin(String idToken, String provider) {
        try {
            logger.info("Processing social login with provider: {}", provider);

            // Validate token with Firebase
            String uid = firebaseAuthService.extractUidFromToken(idToken);

            // Check if user exists in our database
            User existingUser = userRepository.findByUid(uid).orElse(null);

            if (existingUser != null) {
                // Existing user - update last login and return
                userRepository.updateLastLogin(uid);

                AuthResponseDTO.UserDataDTO userData = new AuthResponseDTO.UserDataDTO(
                        existingUser.getUid(),
                        existingUser.getEmail(),
                        existingUser.getDisplayName(),
                        existingUser.getRole()
                );
                userData.setEmailVerified(existingUser.isEmailVerified());
                userData.setPremium(existingUser.isPremiumUser());
                userData.setPhotoURL(existingUser.getPhotoURL());

                logger.info("Social login successful for existing user: {}", uid);
                return AuthResponseDTO.success("Login successful", userData, idToken);
            } else {
                // New user - create account
                UserRecord firebaseUser = firebaseAuthService.getUserByUid(uid);
                User newUser = firebaseAuthService.convertFirebaseUserToUser(firebaseUser);
                newUser.setProvider(provider);

                // Save to database
                newUser = userRepository.save(newUser);

                // Create default profile
                userProfileRepository.createDefaultProfile(newUser.getUid());

                // Set user role
                firebaseAuthService.setUserRole(newUser.getUid(), "USER");

                AuthResponseDTO.UserDataDTO userData = new AuthResponseDTO.UserDataDTO(
                        newUser.getUid(),
                        newUser.getEmail(),
                        newUser.getDisplayName(),
                        newUser.getRole()
                );
                userData.setEmailVerified(newUser.isEmailVerified());
                userData.setPremium(newUser.isPremiumUser());
                userData.setPhotoURL(newUser.getPhotoURL());

                logger.info("Social login successful for new user: {}", uid);
                return AuthResponseDTO.success("Account created successfully", userData, idToken);
            }

        } catch (FirebaseAuthException e) {
            logger.error("Social login failed - Firebase error: {}", e.getMessage());
            return AuthResponseDTO.error("Social login failed: " + e.getMessage());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Social login failed - Database error: {}", e.getMessage());
            return AuthResponseDTO.error("Social login failed due to database error");
        } catch (IllegalArgumentException e) {
            logger.error("Social login failed - Invalid argument: {}", e.getMessage());
            return AuthResponseDTO.error("Social login failed due to invalid input");
        }
    }

    /**
     * Initiates password reset process
     */
    public AuthResponseDTO initiatePasswordReset(String email) {
        try {
            logger.info("Initiating password reset for email: {}", email);

            // Check if user exists
            if (!userRepository.existsByEmail(email)) {
                logger.warn("Password reset requested for non-existent email: {}", email);
                // Don't reveal that email doesn't exist for security
                return AuthResponseDTO.success(
                        "If an account with this email exists, you will receive a password reset link.",
                        null,
                        null
                );
            }

            // Generate password reset link
            @SuppressWarnings("unused")
            String resetLink = firebaseAuthService.generatePasswordResetLink(email);
            logger.info("Password reset link generated for: {}", email);

            // TODO: Send password reset email

            return AuthResponseDTO.success(
                    "Password reset link has been sent to your email.",
                    null,
                    null
            );

        } catch (FirebaseAuthException e) {
            logger.error("Password reset failed for {}: {}", email, e.getMessage());
            return AuthResponseDTO.error("Failed to send password reset link");
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Database error during password reset for {}: {}", email, e.getMessage());
            return AuthResponseDTO.error("Password reset failed due to database error");
        } catch (IllegalArgumentException e) {
            logger.error("Invalid email for password reset: {}", email);
            return AuthResponseDTO.error("Invalid email address");
        }
    }

    /**
     * Refreshes user authentication token
     */
    public AuthResponseDTO refreshToken(String refreshToken) {
        try {
            logger.debug("Refreshing authentication token");

            // Note: Firebase Admin SDK doesn't handle refresh tokens directly
            // This would typically be handled by the client SDK
            // For now, we'll validate the current token

            return validateToken(refreshToken);

        } catch (Exception e) {
            logger.error("Token refresh failed: {}", e.getMessage());
            return AuthResponseDTO.error("Token refresh failed");
        }
    }

    /**
     * Logs out user (client-side operation mainly)
     */
    public AuthResponseDTO logout(String uid) {
        try {
            logger.info("User logout: {}", uid);

            // Update last activity or logout timestamp if needed
            // Most logout logic is handled client-side with Firebase

            return AuthResponseDTO.success("Logout successful", null, null);

        } catch (Exception e) {
            logger.error("Logout failed for user {}: {}", uid, e.getMessage());
            return AuthResponseDTO.error("Logout failed");
        }
    }

    /**
     * Deactivates user account
     */
    public AuthResponseDTO deactivateAccount(String uid) {
        try {
            logger.info("Deactivating account for user: {}", uid);

            // Soft delete in our database
            userRepository.softDelete(uid);

            // Disable in Firebase
            firebaseAuthService.disableUser(uid);

            logger.info("Account deactivated successfully: {}", uid);
            return AuthResponseDTO.success("Account deactivated successfully", null, null);

        } catch (FirebaseAuthException e) {
            logger.error("Failed to deactivate Firebase account {}: {}", uid, e.getMessage());
            return AuthResponseDTO.error("Failed to deactivate account in authentication system");
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Failed to deactivate account in database {}: {}", uid, e.getMessage());
            return AuthResponseDTO.error("Failed to deactivate account in database");
        } catch (IllegalArgumentException e) {
            logger.error("Invalid UID for account deactivation: {}", uid);
            return AuthResponseDTO.error("Invalid user ID");
        }
    }
}