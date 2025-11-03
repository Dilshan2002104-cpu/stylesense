package com.stylesense.spring.backend.security;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.google.firebase.auth.FirebaseAuthException;
import com.stylesense.spring.backend.service.FirebaseAuthService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Firebase JWT Authentication Filter for Spring Security.
 * 
 * This filter:
 * 1. Extracts Firebase JWT token from Authorization header
 * 2. Validates the token using FirebaseAuthService
 * 3. Creates Spring Security authentication context
 * 4. Sets user authorities based on Firebase custom claims
 * 
 * The filter runs once per request and skips public endpoints.
 */
@Component
@SuppressWarnings("RedundantCatch")
public class FirebaseAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private FirebaseAuthService firebaseAuthService;

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Extract JWT token from Authorization header
            String token = extractTokenFromRequest(request);
            
            if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Validate token and get user details
                String firebaseUid = firebaseAuthService.validateTokenAndGetUid(token);
                
                if (firebaseUid != null) {
                    // Get user authorities from Firebase custom claims
                    List<SimpleGrantedAuthority> authorities = getUserAuthorities(firebaseUid);
                    
                    // Create authentication token
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(firebaseUid, null, authorities);
                    
                    // Set authentication details
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // Set authentication in security context
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            // Log the error but don't fail the filter chain
            logger.error("Firebase authentication error: " + e.getMessage(), e);
        }
        
        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from the Authorization header.
     * 
     * @param request HTTP request
     * @return JWT token without "Bearer " prefix, or null if not found
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);
        
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length());
        }
        
        return null;
    }

    /**
     * Get user authorities based on Firebase custom claims.
     * 
     * @param firebaseUid Firebase user UID
     * @return List of granted authorities
     */
    private List<SimpleGrantedAuthority> getUserAuthorities(String firebaseUid) {
        try {
            // Get custom claims from Firebase
            Map<String, Object> customClaims = firebaseAuthService.getCustomClaims(firebaseUid);
            
            // Extract role from custom claims
            String role = (String) customClaims.get("role");
            if (role != null) {
                return List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
            }
            
            // Default role for authenticated users
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
            
        } catch (FirebaseAuthException e) {
            logger.error("Firebase error getting user authorities for UID: " + firebaseUid, e);
            // Return default user role on Firebase error
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
        } catch (RuntimeException e) {
            logger.error("Runtime error getting user authorities for UID: " + firebaseUid, e);
            // Return default user role on error
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
        }
    }

    /**
     * Skip filter for public endpoints to improve performance.
     * Override this method to define which requests should skip authentication.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        String method = request.getMethod();
        
        // Skip authentication for public endpoints
        return (path.equals("/api/auth/register") && "POST".equals(method)) ||
               (path.equals("/api/auth/social-login") && "POST".equals(method)) ||
               (path.equals("/api/auth/forgot-password") && "POST".equals(method)) ||
               (path.equals("/api/auth/health") && "GET".equals(method)) ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/swagger-resources") ||
               path.startsWith("/webjars") ||
               path.equals("/swagger-ui.html") ||
               path.startsWith("/actuator/health");
    }
}