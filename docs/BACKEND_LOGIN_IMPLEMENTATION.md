# Backend Login Endpoint Implementation Guide

## 🚨 Important: You Need to Add a Login Endpoint

Your Spring Boot backend currently has a `register` endpoint, but you need to add a `login` endpoint for the mobile app to authenticate users.

## Required Endpoint

### `POST /api/auth/login`

**Purpose:** Authenticate user with email and password using Firebase Admin SDK

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "rememberMe": false
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "user": {
    "uid": "firebase-user-id",
    "email": "user@example.com",
    "displayName": "John Doe",
    "emailVerified": true
  },
  "token": "custom-jwt-token-or-firebase-token",
  "refreshToken": "optional-refresh-token",
  "expiresAt": "2024-01-01T00:00:00Z"
}
```

---

## Implementation Options

### Option 1: Firebase Custom Token (Recommended)

Add this method to your `AuthController.java`:

```java
@PostMapping("/login")
@Operation(summary = "User login", description = "Authenticates user with email and password")
@ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login successful"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
})
public ResponseEntity<AuthResponseDTO> loginUser(
        @Valid @RequestBody UserLoginDTO loginDTO) {
    
    try {
        logger.info("Login request received for email: {}", loginDTO.getEmail());
        
        AuthResponseDTO response = authService.loginUser(loginDTO);
        
        if (response.isSuccess()) {
            logger.info("User login successful: {}", loginDTO.getEmail());
            return ResponseEntity.ok(response);
        } else {
            logger.warn("User login failed: {}", response.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

    } catch (Exception e) {
        logger.error("Unexpected error during login: {}", e.getMessage());
        AuthResponseDTO errorResponse = AuthResponseDTO.error("Login failed due to server error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
```

### Add to `AuthService.java`:

```java
public AuthResponseDTO loginUser(UserLoginDTO loginDTO) {
    try {
        // Get user by email from Firestore
        Optional<User> userOpt = userRepository.findByEmail(loginDTO.getEmail());
        
        if (userOpt.isEmpty()) {
            return AuthResponseDTO.error("Invalid email or password");
        }
        
        User user = userOpt.get();
        
        // Verify password using Firebase Authentication REST API
        // Or use your own password verification if you're storing hashed passwords
        
        // For Firebase Admin SDK, you can create a custom token:
        String customToken = FirebaseAuth.getInstance()
            .createCustomToken(user.getUid());
        
        // Create user data DTO
        UserDataDTO userData = new UserDataDTO();
        userData.setUid(user.getUid());
        userData.setEmail(user.getEmail());
        userData.setDisplayName(user.getDisplayName());
        userData.setEmailVerified(user.isEmailVerified());
        
        // Return success response with token
        AuthResponseDTO response = AuthResponseDTO.success(
            "Login successful",
            userData,
            customToken
        );
        
        logger.info("Login successful for user: {}", loginDTO.getEmail());
        return response;
        
    } catch (FirebaseAuthException e) {
        logger.error("Firebase error during login: {}", e.getMessage());
        return AuthResponseDTO.error("Authentication failed");
    } catch (Exception e) {
        logger.error("Unexpected error during login: {}", e.getMessage());
        return AuthResponseDTO.error("Login failed");
    }
}
```

---

### Option 2: Use Firebase Authentication REST API

If you want to use Firebase's native email/password authentication:

```java
public AuthResponseDTO loginUser(UserLoginDTO loginDTO) {
    try {
        // Firebase REST API endpoint for email/password sign-in
        String firebaseApiKey = "YOUR_FIREBASE_API_KEY"; // From Firebase Console
        String url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + firebaseApiKey;
        
        // Prepare request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("email", loginDTO.getEmail());
        requestBody.put("password", loginDTO.getPassword());
        requestBody.put("returnSecureToken", true);
        
        // Make HTTP request to Firebase
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Map> response = restTemplate.postForEntity(
            url,
            requestBody,
            Map.class
        );
        
        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseBody = response.getBody();
            String idToken = (String) responseBody.get("idToken");
            String refreshToken = (String) responseBody.get("refreshToken");
            
            // Get user from Firestore
            Optional<User> userOpt = userRepository.findByEmail(loginDTO.getEmail());
            
            if (userOpt.isEmpty()) {
                return AuthResponseDTO.error("User not found");
            }
            
            User user = userOpt.get();
            
            // Create user data DTO
            UserDataDTO userData = new UserDataDTO();
            userData.setUid(user.getUid());
            userData.setEmail(user.getEmail());
            userData.setDisplayName(user.getDisplayName());
            
            // Return success response
            AuthResponseDTO authResponse = AuthResponseDTO.success(
                "Login successful",
                userData,
                idToken
            );
            authResponse.setRefreshToken(refreshToken);
            
            return authResponse;
        } else {
            return AuthResponseDTO.error("Invalid credentials");
        }
        
    } catch (Exception e) {
        logger.error("Login error: {}", e.getMessage());
        return AuthResponseDTO.error("Authentication failed");
    }
}
```

---

### Option 3: JWT Token (Custom Authentication)

If you prefer to use your own JWT tokens instead of Firebase tokens:

**Add JWT dependencies to `pom.xml`:**
```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
```

**Create JwtTokenProvider:**
```java
@Component
public class JwtTokenProvider {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    public String generateToken(String uid, String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        return Jwts.builder()
                .setSubject(uid)
                .claim("email", email)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }
    
    public String getUidFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
        
        return claims.getSubject();
    }
    
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

**Add to application.properties:**
```properties
jwt.secret=your-secret-key-change-this-in-production
jwt.expiration=86400000
```

---

## Which Option Should You Use?

### Use Option 1 (Firebase Custom Token) if:
- You want to leverage Firebase's user management
- You're already using Firebase for other features
- You want Firebase to handle token validation

### Use Option 2 (Firebase REST API) if:
- You want Firebase to handle password verification
- You don't want to store passwords yourself
- You want to use Firebase's built-in security features

### Use Option 3 (Custom JWT) if:
- You want full control over authentication
- You're storing hashed passwords in your database
- You want to minimize Firebase dependencies

---

## Testing the Login Endpoint

### Using Postman:

**Request:**
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123",
  "rememberMe": false
}
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "user": {
    "uid": "abc123",
    "email": "test@example.com",
    "displayName": "Test User",
    "emailVerified": true
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresAt": "2024-01-01T00:00:00Z"
}
```

---

## CORS Configuration

Make sure your backend allows requests from the mobile app:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
```

---

## Next Steps

1. **Choose an authentication approach** (Option 1, 2, or 3)
2. **Implement the login endpoint** in your backend
3. **Test with Postman** to ensure it works
4. **Update the mobile app** if needed (the current implementation should work as-is)
5. **Test end-to-end** from mobile app to backend

---

## 🎉 Once Implemented

After adding the login endpoint:
1. Start your Spring Boot backend: `mvn spring-boot:run`
2. Update API_BASE_URL in `src/services/api.js`
3. Start the mobile app: `npm start`
4. Test the login flow!

**Questions?** Check the Spring Boot logs for detailed error messages.
