package com.stylesense.spring.backend.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylesense.spring.backend.dto.AuthResponseDTO;
import com.stylesense.spring.backend.dto.UserRegistrationDTO;
import com.stylesense.spring.backend.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST Controller for authentication operations
 * Handles user registration, login, token validation, and authentication-related operations
 */

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User authentication and registration endpoints")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * User registration endpoint
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with email and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "User already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> registerUser(
            @Parameter(description = "User registration data", required = true)
            @Valid @RequestBody UserRegistrationDTO registrationDTO) {
        
        try {
            logger.info("Registration request received for email: {}", registrationDTO.getEmail());
            
            // Validate terms acceptance
            if (!registrationDTO.isAcceptTerms()) {
                AuthResponseDTO errorResponse = AuthResponseDTO.error("You must accept the terms and conditions");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            AuthResponseDTO response = authService.registerUser(registrationDTO);
            
            if (response.isSuccess()) {
                logger.info("User registration successful: {}", registrationDTO.getEmail());
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                logger.warn("User registration failed: {}", response.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            logger.error("Unexpected error during registration: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Registration failed due to server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Token validation endpoint
     */
    @PostMapping("/validate")
    @Operation(summary = "Validate authentication token", description = "Validates Firebase JWT token and returns user information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token is valid"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired token"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> validateToken(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            logger.debug("Token validation request received");

            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                AuthResponseDTO errorResponse = AuthResponseDTO.error("Invalid authorization header format");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }

            String idToken = authorizationHeader.substring(7); // Remove "Bearer " prefix
            AuthResponseDTO response = authService.validateToken(idToken);

            if (response.isSuccess()) {
                logger.debug("Token validation successful");
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Token validation failed: {}", response.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

        } catch (Exception e) {
            logger.error("Unexpected error during token validation: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Token validation failed due to server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Social login endpoint (Google, Facebook, etc.)
     */
    @PostMapping("/social-login")
    @Operation(summary = "Social login", description = "Authenticates user via social providers (Google, Facebook)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid social token"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> socialLogin(
            @Parameter(description = "Social login request", required = true)
            @RequestBody Map<String, String> socialLoginRequest) {
        
        try {
            String idToken = socialLoginRequest.get("idToken");
            String provider = socialLoginRequest.get("provider");

            logger.info("Social login request received for provider: {}", provider);

            if (idToken == null || provider == null) {
                AuthResponseDTO errorResponse = AuthResponseDTO.error("Missing idToken or provider");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            AuthResponseDTO response = authService.socialLogin(idToken, provider);

            if (response.isSuccess()) {
                logger.info("Social login successful for provider: {}", provider);
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Social login failed: {}", response.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

        } catch (Exception e) {
            logger.error("Unexpected error during social login: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Social login failed due to server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Password reset request endpoint
     */
    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset", description = "Sends password reset email to user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset email sent"),
            @ApiResponse(responseCode = "400", description = "Invalid email"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> forgotPassword(
            @Parameter(description = "Password reset request", required = true)
            @RequestBody Map<String, String> resetRequest) {
        
        try {
            String email = resetRequest.get("email");
            
            logger.info("Password reset request for email: {}", email);

            if (email == null || email.trim().isEmpty()) {
                AuthResponseDTO errorResponse = AuthResponseDTO.error("Email is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            AuthResponseDTO response = authService.initiatePasswordReset(email);
            
            // Always return success for security (don't reveal if email exists)
            logger.info("Password reset request processed for email: {}", email);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Unexpected error during password reset: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Password reset request failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Token refresh endpoint
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh authentication token", description = "Refreshes the authentication token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid refresh token"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> refreshToken(
            @Parameter(description = "Refresh token request", required = true)
            @RequestBody Map<String, String> refreshRequest) {
        
        try {
            String refreshToken = refreshRequest.get("refreshToken");
            
            logger.debug("Token refresh request received");

            if (refreshToken == null) {
                AuthResponseDTO errorResponse = AuthResponseDTO.error("Refresh token is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            AuthResponseDTO response = authService.refreshToken(refreshToken);

            if (response.isSuccess()) {
                logger.debug("Token refresh successful");
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Token refresh failed: {}", response.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

        } catch (Exception e) {
            logger.error("Unexpected error during token refresh: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Token refresh failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Logout endpoint
     */
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logs out the current user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> logout(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            logger.info("Logout request received");

            // Extract user ID from token for logging (optional)
            String uid = null;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                // Token validation is optional for logout
                try {
                    String idToken = authorizationHeader.substring(7);
                    AuthResponseDTO validateResponse = authService.validateToken(idToken);
                    if (validateResponse.isSuccess() && validateResponse.getUser() != null) {
                        uid = validateResponse.getUser().getUid();
                    }
                } catch (Exception e) {
                    logger.debug("Could not extract user ID from token during logout: {}", e.getMessage());
                }
            }

            AuthResponseDTO response = authService.logout(uid);
            
            logger.info("Logout successful for user: {}", uid != null ? uid : "unknown");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Unexpected error during logout: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Logout failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Account deactivation endpoint
     */
    @PostMapping("/deactivate")
    @Operation(summary = "Deactivate user account", description = "Deactivates the current user's account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account deactivated successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthResponseDTO> deactivateAccount(
            @Parameter(description = "Firebase ID token", required = true)
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            logger.info("Account deactivation request received");

            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                AuthResponseDTO errorResponse = AuthResponseDTO.error("Authorization required");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }

            String idToken = authorizationHeader.substring(7);
            
            // Validate token and get user ID
            AuthResponseDTO validateResponse = authService.validateToken(idToken);
            if (!validateResponse.isSuccess()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(validateResponse);
            }

            String uid = validateResponse.getUser().getUid();
            AuthResponseDTO response = authService.deactivateAccount(uid);

            if (response.isSuccess()) {
                logger.info("Account deactivated successfully: {}", uid);
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Account deactivation failed: {}", response.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            logger.error("Unexpected error during account deactivation: {}", e.getMessage());
            AuthResponseDTO errorResponse = AuthResponseDTO.error("Account deactivation failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Health check endpoint for authentication service
     */
    @GetMapping("/health")
    @Operation(summary = "Authentication service health check", description = "Checks if authentication service is running")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = Map.of(
                "service", "StyleSense Authentication Service",
                "status", "UP",
                "timestamp", System.currentTimeMillis(),
                "version", "1.0.0"
        );
        return ResponseEntity.ok(response);
    }
}