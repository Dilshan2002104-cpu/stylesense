package com.stylesense.spring.backend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.firebase.auth.FirebaseAuthException;
import com.stylesense.spring.backend.dto.AuthResponseDTO;
import com.stylesense.spring.backend.dto.UserProfileDTO;
import com.stylesense.spring.backend.model.User;
import com.stylesense.spring.backend.model.UserProfile;
import com.stylesense.spring.backend.service.AuthService;
import com.stylesense.spring.backend.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST Controller for user management operations
 * Handles user profile management, preferences, and user-related operations
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "User profile and preference management endpoints")
@CrossOrigin(origins = "*", maxAge = 3600)
@SuppressWarnings("RedundantCatch")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Retrieves the current user's profile information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> getUserProfile(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            // Validate token and get user ID
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            // Get user basic info
            Optional<User> userOpt = userService.getUserByUid(uid);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("User not found"));
            }

            User user = userOpt.get();

            // Get user profile
            Optional<UserProfile> profileOpt = userService.getUserProfile(uid);
            UserProfile profile = profileOpt.orElse(null);

            Map<String, Object> response = createSuccessResponse("Profile retrieved successfully");
            response.put("user", user);
            response.put("profile", profile);
            response.put("isProfileComplete", userService.isProfileComplete(uid));

            logger.debug("Profile retrieved for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error retrieving user profile: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve profile"));
        }
    }

    /**
     * Update user basic information
     */
    @PutMapping("/profile/basic")
    @Operation(summary = "Update basic user info", description = "Updates basic user information like name and phone")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Basic info updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateBasicInfo(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "Basic user information", required = true)
            @Valid @RequestBody UserProfileDTO updateDTO) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            User updatedUser = userService.updateUserBasicInfo(uid, updateDTO);
            
            Map<String, Object> response = createSuccessResponse("Basic information updated successfully");
            response.put("user", updatedUser);

            logger.info("Basic info updated for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Error updating basic info: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update basic information"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument during basic info update: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid input data"));
        } catch (RuntimeException e) {
            logger.error("Unexpected error updating basic info: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Update failed"));
        }
    }

    /**
     * Update user profile information
     */
    @PutMapping("/profile")
    @Operation(summary = "Update user profile", description = "Updates detailed user profile information including preferences")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateProfile(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "User profile information", required = true)
            @Valid @RequestBody UserProfileDTO profileDTO) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            UserProfile updatedProfile = userService.updateUserProfile(uid, profileDTO);
            
            Map<String, Object> response = createSuccessResponse("Profile updated successfully");
            response.put("profile", updatedProfile);
            response.put("isProfileComplete", userService.isProfileComplete(uid));

            logger.info("Profile updated for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Error updating profile: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update profile"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument during profile update: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid profile data"));
        }
    }

    /**
     * Update style preferences
     */
    @PutMapping("/preferences/style")
    @Operation(summary = "Update style preferences", description = "Updates user's style preferences and fashion choices")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Style preferences updated successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateStylePreferences(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "Style preferences", required = true)
            @RequestBody Map<String, Object> stylePreferences) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            @SuppressWarnings("unchecked")
            List<String> preferredStyles = (List<String>) stylePreferences.get("preferredStyles");
            @SuppressWarnings("unchecked")
            List<String> favoriteColors = (List<String>) stylePreferences.get("favoriteColors");
            String budgetRange = (String) stylePreferences.get("budgetRange");

            userService.updateStylePreferences(uid, preferredStyles, favoriteColors, budgetRange);
            
            Map<String, Object> response = createSuccessResponse("Style preferences updated successfully");

            logger.info("Style preferences updated for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Error updating style preferences: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update style preferences"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid style preferences data: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid style preferences data"));
        }
    }

    /**
     * Update notification preferences
     */
    @PutMapping("/preferences/notifications")
    @Operation(summary = "Update notification preferences", description = "Updates user's notification settings")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification preferences updated successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateNotificationPreferences(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "Notification preferences", required = true)
            @RequestBody Map<String, Object> notificationPreferences) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            // Handle both Boolean and String types for notification preferences
            Object pushObj = notificationPreferences.getOrDefault("pushNotifications", true);
            boolean pushNotifications = switch (pushObj) {
                case Boolean boolValue -> boolValue;
                case String strValue -> Boolean.parseBoolean(strValue);
                default -> true;
            };
            
            Object emailObj = notificationPreferences.getOrDefault("emailNotifications", true);
            boolean emailNotifications = switch (emailObj) {
                case Boolean boolValue -> boolValue;
                case String strValue -> Boolean.parseBoolean(strValue);
                default -> true;
            };

            userService.updateNotificationPreferences(uid, pushNotifications, emailNotifications);
            
            Map<String, Object> response = createSuccessResponse("Notification preferences updated successfully");

            logger.info("Notification preferences updated for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Error updating notification preferences: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update notification preferences"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid notification preferences: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid notification preferences"));
        }
    }

    /**
     * Update privacy settings
     */
    @PutMapping("/preferences/privacy")
    @Operation(summary = "Update privacy settings", description = "Updates user's privacy and data sharing settings")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Privacy settings updated successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updatePrivacySettings(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "Privacy settings", required = true)
            @RequestBody Map<String, Object> privacySettings) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            String privacyLevel = (String) privacySettings.getOrDefault("privacyLevel", "PUBLIC");
            
            // Handle both Boolean and String types for shareDataForRecommendations using switch pattern matching
            Object shareDataObj = privacySettings.getOrDefault("shareDataForRecommendations", true);
            boolean shareDataForRecommendations = switch (shareDataObj) {
                case Boolean boolValue -> boolValue;
                case String strValue -> Boolean.parseBoolean(strValue);
                default -> true;
            };

            userService.updatePrivacySettings(uid, privacyLevel, shareDataForRecommendations);
            
            Map<String, Object> response = createSuccessResponse("Privacy settings updated successfully");

            logger.info("Privacy settings updated for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Error updating privacy settings: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update privacy settings"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid privacy settings: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid privacy settings"));
        }
    }

    /**
     * Upload user photo/avatar
     */
    @PostMapping("/profile/photo")
    @Operation(summary = "Update user photo", description = "Updates user's profile photo/avatar")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Photo updated successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateUserPhoto(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "Photo URL", required = true)
            @RequestBody Map<String, String> photoRequest) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            String photoURL = photoRequest.get("photoURL");
            if (photoURL == null || photoURL.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("Photo URL is required"));
            }

            User updatedUser = userService.updateUserPhoto(uid, photoURL);
            
            Map<String, Object> response = createSuccessResponse("Photo updated successfully");
            response.put("user", updatedUser);

            logger.info("Photo updated for user: {}", uid);
            return ResponseEntity.ok(response);

        } catch (ExecutionException | InterruptedException e) {
            logger.error("Error updating user photo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update photo"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid photo data: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid photo data"));
        }
    }

    /**
     * Upgrade to premium account
     */
    @PostMapping("/upgrade-premium")
    @Operation(summary = "Upgrade to premium", description = "Upgrades user account to premium")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Upgraded to premium successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> upgradeToPremium(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            userService.upgradeUserToPremium(uid);
            
            Map<String, Object> response = createSuccessResponse("Account upgraded to premium successfully");

            logger.info("User upgraded to premium: {}", uid);
            return ResponseEntity.ok(response);

        } catch (FirebaseAuthException e) {
            logger.error("Firebase error upgrading user to premium: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Authentication error during upgrade"));
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Database error upgrading user to premium: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to upgrade to premium"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid upgrade request: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid upgrade request"));
        }
    }

    /**
     * Get user statistics (for admin or user insights)
     */
    @GetMapping("/stats")
    @Operation(summary = "Get user statistics", description = "Retrieves user-related statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> getUserStats(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            String uid = validateTokenAndGetUid(authorizationHeader);
            if (uid == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or missing token"));
            }

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalActiveUsers", userService.getActiveUserCount());
            stats.put("isProfileComplete", userService.isProfileComplete(uid));
            
            // Get user info
            Optional<User> userOpt = userService.getUserByUid(uid);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                stats.put("isPremium", user.isPremiumUser());
                stats.put("role", user.getRole());
                stats.put("memberSince", user.getCreatedAt());
            }

            Map<String, Object> response = createSuccessResponse("Statistics retrieved successfully");
            response.put("stats", stats);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error retrieving user stats: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve statistics"));
        }
    }

    // Helper methods

    private String validateTokenAndGetUid(String authorizationHeader) {
        try {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return null;
            }

            String idToken = authorizationHeader.substring(7);
            AuthResponseDTO validateResponse = authService.validateToken(idToken);
            
            if (validateResponse.isSuccess() && validateResponse.getUser() != null) {
                return validateResponse.getUser().getUid();
            }
            
            return null;
        } catch (Exception e) {
            logger.warn("Token validation failed: {}", e.getMessage());
            return null;
        }
    }

    private Map<String, Object> createSuccessResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}