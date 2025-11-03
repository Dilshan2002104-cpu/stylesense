package com.stylesense.spring.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for authentication response (login/registration success)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponseDTO {

    private boolean success;
    private String message;
    private UserDataDTO user;
    private String token;
    private String refreshToken;
    private LocalDateTime expiresAt;
    private List<String> permissions;

    // Default constructor
    public AuthResponseDTO() {}

    // Success constructor
    public AuthResponseDTO(boolean success, String message, UserDataDTO user, String token) {
        this.success = success;
        this.message = message;
        this.user = user;
        this.token = token;
    }

    // Error constructor
    public AuthResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Static factory methods
    public static AuthResponseDTO success(String message, UserDataDTO user, String token) {
        return new AuthResponseDTO(true, message, user, token);
    }

    public static AuthResponseDTO error(String message) {
        return new AuthResponseDTO(false, message);
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UserDataDTO getUser() {
        return user;
    }

    public void setUser(UserDataDTO user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }

    /**
     * Nested DTO for user data in auth response
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class UserDataDTO {
        private String uid;
        private String email;
        private String displayName;
        private String photoURL;
        private String role;
        
        @JsonProperty("isEmailVerified")
        private boolean isEmailVerified;
        
        @JsonProperty("isPremium")
        private boolean isPremium;

        // Default constructor
        public UserDataDTO() {}

        // Constructor
        public UserDataDTO(String uid, String email, String displayName, String role) {
            this.uid = uid;
            this.email = email;
            this.displayName = displayName;
            this.role = role;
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

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public boolean isEmailVerified() {
            return isEmailVerified;
        }

        public void setEmailVerified(boolean emailVerified) {
            isEmailVerified = emailVerified;
        }

        public boolean isPremium() {
            return isPremium;
        }

        public void setPremium(boolean premium) {
            isPremium = premium;
        }
    }
}