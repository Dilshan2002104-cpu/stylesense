package com.stylesense.spring.backend.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Firebase Authentication Entry Point for Spring Security.
 * 
 * This component handles authentication failures and unauthorized access attempts.
 * When a user tries to access a protected resource without valid authentication,
 * this entry point returns a structured JSON error response.
 * 
 * Key Features:
 * - Standardized error response format
 * - HTTP 401 Unauthorized status
 * - JSON response with error details
 * - Timestamp for debugging
 */
@Component
public class FirebaseAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Handle authentication failures by returning a structured JSON error response.
     * 
     * @param request HTTP request that resulted in authentication failure
     * @param response HTTP response to customize
     * @param authException Exception that triggered this entry point
     * @throws IOException if an error occurs while writing the response
     * @throws ServletException if a servlet-related error occurs
     */
    @Override
    public void commence(HttpServletRequest request, 
                        HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
        
        // Set response status and content type
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        // Create structured error response
        Map<String, Object> errorResponse = createErrorResponse(request, authException);
        
        // Write JSON response
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    /**
     * Create a structured error response with relevant details.
     * 
     * @param request HTTP request that failed authentication
     * @param authException Authentication exception that occurred
     * @return Map containing error details for JSON serialization
     */
    private Map<String, Object> createErrorResponse(HttpServletRequest request, 
                                                   AuthenticationException authException) {
        Map<String, Object> errorResponse = new HashMap<>();
        
        // Error details
        errorResponse.put("error", "Unauthorized");
        errorResponse.put("message", "Authentication required to access this resource");
        errorResponse.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("path", request.getRequestURI());
        
        // Add exception details for debugging (only include message for security)
        if (authException != null && authException.getMessage() != null) {
            errorResponse.put("details", authException.getMessage());
        }
        
        // Additional context
        errorResponse.put("suggestion", "Please provide a valid Firebase JWT token in the Authorization header");
        
        return errorResponse;
    }
}