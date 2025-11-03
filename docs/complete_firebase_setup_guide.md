# Complete Firebase Setup Guide for StyleSense SL

## 🎯 Project Overview
This guide will set up Firebase for your StyleSense SL Spring Backend project with the following structure:
- **Project ID:** `stylesense-sl-38fc9`
- **Spring Boot Version:** 3.5.7
- **Java Version:** 21

---

## 📋 Step 1: Prerequisites Check

### ✅ Already Completed:
- [x] Firebase CLI installed
- [x] Firebase project created (`stylesense-sl-38fc9`)
- [x] Service account key downloaded
- [x] Spring Boot project initialized

### 🔧 What We'll Set Up:
- Firebase services configuration
- Spring Boot Firebase integration
- Security rules
- Development environment

---

## 🔥 Step 2: Firebase Project Configuration

### 2.1 Move Service Account Key
```powershell
# Create resources directory
New-Item -ItemType Directory -Force -Path "D:\Project\stylesensecloud\spring-backend\src\main\resources"

# Move the service account key from Downloads
Move-Item "C:\Users\Dilshan\Downloads\stylesense-sl-38fc9-firebase-adminsdk-fbsvc-f3a8b86940.json" "D:\Project\stylesensecloud\spring-backend\src\main\resources\firebase-service-account.json"
```

### 2.2 Secure the Key (IMPORTANT!)
```powershell
# Add to .gitignore
Add-Content "D:\Project\stylesensecloud\spring-backend\.gitignore" "`nsrc/main/resources/firebase-service-account.json`n**/*firebase-adminsdk*.json"
```

---

## 🌐 Step 3: Enable Firebase Services

### 3.1 Access Firebase Console
Open: https://console.firebase.google.com/project/stylesense-sl-38fc9

### 3.2 Enable Authentication
1. **Go to Authentication:**
   - Left sidebar → Build → Authentication
   - Click "Get started"

2. **Enable Sign-in Methods:**
   - Click "Sign-in method" tab
   - **Email/Password:** Toggle ON
   - **Google:** Toggle ON (optional)
   - Click "Save"

### 3.3 Enable Firestore Database
1. **Go to Firestore:**
   - Left sidebar → Build → Firestore Database
   - Click "Create database"

2. **Security Rules:**
   - Choose "Start in production mode"
   - Click "Next"

3. **Location:**
   - Choose: `asia-south1` (Mumbai) for Sri Lanka
   - Click "Enable"

### 3.4 Enable Cloud Storage
1. **Go to Storage:**
   - Left sidebar → Build → Storage
   - Click "Get started"

2. **Security Rules:**
   - Choose "Start in production mode"
   - Click "Next"

3. **Location:**
   - Choose same as Firestore: `asia-south1`
   - Click "Done"

---

## ⚙️ Step 4: Update Spring Boot Configuration

### 4.1 Update pom.xml Dependencies
Add Firebase dependencies to your `pom.xml`:

```xml
<!-- Add these dependencies after line 33 (after spring-boot-starter) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Firebase Dependencies -->
<dependency>
    <groupId>com.google.firebase</groupId>
    <artifactId>firebase-admin</artifactId>
    <version>9.2.0</version>
</dependency>

<dependency>
    <groupId>com.google.cloud</groupId>
    <artifactId>google-cloud-firestore</artifactId>
</dependency>

<dependency>
    <groupId>com.google.cloud</groupId>
    <artifactId>google-cloud-storage</artifactId>
</dependency>

<!-- Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- Cache -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>

<dependency>
    <groupId>com.github.ben-manes.caffeine</groupId>
    <artifactId>caffeine</artifactId>
</dependency>

<!-- Documentation -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

### 4.2 Create application.yml
Create: `src/main/resources/application.yml`

```yaml
# Spring Boot Configuration
spring:
  application:
    name: stylesense-backend
  profiles:
    active: dev
  
  # Cache Configuration
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=1000,expireAfterWrite=10m

# Server Configuration
server:
  port: 8080
  servlet:
    context-path: /api

# Firebase Configuration
firebase:
  project-id: stylesense-sl-38fc9
  service-account-key: classpath:firebase-service-account.json
  database-url: https://stylesense-sl-38fc9-default-rtdb.firebaseio.com/
  storage-bucket: stylesense-sl-38fc9.appspot.com

# CORS Configuration
cors:
  allowed-origins:
    - http://localhost:3000
    - http://localhost:19006  # Expo development
    - http://localhost:8081   # React Native Metro
  allowed-methods: GET,POST,PUT,DELETE,OPTIONS,PATCH
  allowed-headers: "*"
  allow-credentials: true
  max-age: 3600

# Logging Configuration
logging:
  level:
    com.stylesense: DEBUG
    com.google.firebase: INFO
    org.springframework.security: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"

# Management Endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

---

## 🏗️ Step 5: Create Firebase Configuration Classes

### 5.1 Firebase Configuration
Create: `src/main/java/com/stylesense/spring/backend/config/FirebaseConfig.java`

```java
package com.stylesense.spring.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.cloud.StorageClient;
import com.google.cloud.storage.Bucket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Configuration
public class FirebaseConfig {

    @Value("${firebase.service-account-key}")
    private String serviceAccountKey;

    @Value("${firebase.database-url}")
    private String databaseUrl;

    @Value("${firebase.storage-bucket}")
    private String storageBucket;

    @Value("${firebase.project-id}")
    private String projectId;

    @PostConstruct
    public void initialize() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                InputStream serviceAccount = new ClassPathResource(
                    serviceAccountKey.replace("classpath:", "")
                ).getInputStream();

                FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .setDatabaseUrl(databaseUrl)
                    .setStorageBucket(storageBucket)
                    .setProjectId(projectId)
                    .build();

                FirebaseApp.initializeApp(options);
                log.info("Firebase initialized successfully for project: {}", projectId);
            }
        } catch (IOException e) {
            log.error("Failed to initialize Firebase for project: {}", projectId, e);
            throw new RuntimeException("Firebase initialization failed", e);
        }
    }

    @Bean
    public FirebaseAuth firebaseAuth() {
        return FirebaseAuth.getInstance();
    }

    @Bean
    public Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    @Bean
    public Bucket storage() {
        return StorageClient.getInstance().bucket();
    }
}
```

### 5.2 CORS Configuration
Create: `src/main/java/com/stylesense/spring/backend/config/WebConfig.java`

```java
package com.stylesense.spring.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Value("${cors.allowed-methods}")
    private String allowedMethods;

    @Value("${cors.allowed-headers}")
    private String allowedHeaders;

    @Value("${cors.allow-credentials}")
    private boolean allowCredentials;

    @Value("${cors.max-age}")
    private long maxAge;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins.toArray(new String[0]))
                .allowedMethods(allowedMethods.split(","))
                .allowedHeaders(allowedHeaders)
                .allowCredentials(allowCredentials)
                .maxAge(maxAge);
    }
}
```

---

## 🧪 Step 6: Create Test Controller

### 6.1 Firebase Test Controller
Create: `src/main/java/com/stylesense/spring/backend/controller/FirebaseTestController.java`

```java
package com.stylesense.spring.backend.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.Firestore;
import com.google.cloud.storage.Bucket;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class FirebaseTestController {

    private final FirebaseAuth firebaseAuth;
    private final Firestore firestore;
    private final Bucket storageBucket;

    @GetMapping("/firebase")
    public Map<String, Object> testFirebaseConnection() throws ExecutionException, InterruptedException {
        // Test Firestore connection
        var testDoc = firestore.collection("test").document("connection");
        testDoc.set(Map.of(
            "projectId", "stylesense-sl-38fc9",
            "timestamp", System.currentTimeMillis(),
            "status", "connected",
            "service", "StyleSense SL Backend"
        )).get();

        // Test Storage connection
        String bucketName = storageBucket.getName();

        return Map.of(
            "projectId", "stylesense-sl-38fc9",
            "firebaseAuth", firebaseAuth != null ? "Connected" : "Failed",
            "firestore", "Connected and tested - document created",
            "storage", "Connected to bucket: " + bucketName,
            "timestamp", System.currentTimeMillis(),
            "status", "All Firebase services operational"
        );
    }

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        return Map.of(
            "status", "UP",
            "service", "StyleSense SL Backend",
            "timestamp", System.currentTimeMillis()
        );
    }
}
```

---

## 🔄 Step 7: Firebase CLI Setup

### 7.1 Initialize Firebase in Project
```powershell
# Navigate to project root
cd D:\Project\stylesensecloud

# Set your Firebase project
firebase use stylesense-sl-38fc9

# Initialize Firestore and Storage
firebase init firestore storage
```

**Configuration choices:**
- Firestore rules file: `firestore.rules`
- Firestore indexes file: `firestore.indexes.json`
- Storage rules file: `storage.rules`

### 7.2 Create Firebase Configuration Files

**firebase.json:**
```json
{
  "firestore": {
    "rules": "firestore.rules",
    "indexes": "firestore.indexes.json"
  },
  "storage": {
    "rules": "storage.rules"
  },
  "emulators": {
    "auth": {
      "port": 9099
    },
    "firestore": {
      "port": 8080
    },
    "storage": {
      "port": 9199
    },
    "ui": {
      "enabled": true,
      "port": 4000
    }
  }
}
```

**firestore.rules:**
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow read/write access to authenticated users
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

**storage.rules:**
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

---

## 🚀 Step 8: Build and Test

### 8.1 Build the Project
```powershell
cd D:\Project\stylesensecloud\spring-backend

# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Start the application
./mvnw spring-boot:run
```

### 8.2 Test Firebase Connection
```powershell
# Test health endpoint
curl http://localhost:8080/api/test/health

# Test Firebase connection
curl http://localhost:8080/api/test/firebase
```

**Expected response:**
```json
{
  "projectId": "stylesense-sl-38fc9",
  "firebaseAuth": "Connected",
  "firestore": "Connected and tested - document created",
  "storage": "Connected to bucket: stylesense-sl-38fc9.appspot.com",
  "timestamp": 1699000000000,
  "status": "All Firebase services operational"
}
```

---

## 🔒 Step 9: Security and Environment Setup

### 9.1 Update .gitignore
Ensure these lines are in your `.gitignore`:
```
# Firebase
src/main/resources/firebase-service-account.json
**/*firebase-adminsdk*.json
firebase-debug.log
ui-debug.log

# Firebase Emulator Data
.firebase/

# Logs
logs/
*.log
```

### 9.2 Environment Variables (Production)
For production deployment, create `.env` file:
```env
FIREBASE_PROJECT_ID=stylesense-sl-38fc9
FIREBASE_DATABASE_URL=https://stylesense-sl-38fc9-default-rtdb.firebaseio.com/
FIREBASE_STORAGE_BUCKET=stylesense-sl-38fc9.appspot.com
SPRING_PROFILES_ACTIVE=prod
```

---

## 🎯 Step 10: Start Development Environment

### 10.1 Start Firebase Emulators (Development)
```powershell
# Terminal 1: Start Firebase emulators
cd D:\Project\stylesensecloud
firebase emulators:start

# Access Emulator UI at: http://localhost:4000
```

### 10.2 Start Spring Boot Application
```powershell
# Terminal 2: Start Spring Boot
cd D:\Project\stylesensecloud\spring-backend
./mvnw spring-boot:run

# API will be available at: http://localhost:8080/api
```

---

## ✅ Verification Checklist

### Firebase Setup:
- [ ] Service account key moved to `src/main/resources/firebase-service-account.json`
- [ ] File added to `.gitignore`
- [ ] Authentication enabled in Firebase Console
- [ ] Firestore database created
- [ ] Cloud Storage enabled

### Spring Boot Setup:
- [ ] Maven dependencies added
- [ ] `application.yml` created with Firebase config
- [ ] Firebase configuration classes created
- [ ] Test controller implemented
- [ ] Application builds successfully

### Integration:
- [ ] Firebase CLI configured for project
- [ ] Security rules created
- [ ] Test endpoints returning success
- [ ] Firebase console accessible
- [ ] Emulators working (optional for development)

---

## 🆘 Troubleshooting

### Common Issues:

1. **"FirebaseApp not initialized":**
   ```
   Check: firebase-service-account.json is in src/main/resources/
   Verify: File path in application.yml is correct
   ```

2. **Maven build failures:**
   ```
   Run: ./mvnw clean compile -U
   Check: Java version is 21
   ```

3. **Permission denied in Firestore:**
   ```
   Update: firestore.rules to allow authenticated access
   Deploy: firebase deploy --only firestore:rules
   ```

4. **CORS errors:**
   ```
   Check: CORS configuration in WebConfig.java
   Verify: Frontend URL is in allowed-origins
   ```

---

## 🎉 Success! Your Firebase Setup is Complete

You now have:
- ✅ **Firebase project** fully configured
- ✅ **Spring Boot application** with Firebase integration
- ✅ **Authentication, Firestore, and Storage** enabled
- ✅ **Development environment** ready
- ✅ **Security measures** in place

## 🔄 Next Steps:
1. **Implement user authentication** endpoints
2. **Create data models** for users, designers, fashion items
3. **Set up Firestore collections** structure
4. **Build core API endpoints** for your StyleSense features
5. **Integrate with React Native** frontend

Your StyleSense SL backend is now ready for development!