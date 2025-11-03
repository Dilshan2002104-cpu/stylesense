# Firebase Service Account Setup for StyleSense SL

## 🔥 Your Firebase Project Details

Based on your service account key, here are your project details:

- **Project ID:** `stylesense-sl-38fc9`
- **Project Name:** StyleSense SL
- **Service Account Email:** `firebase-adminsdk-fbsvc@stylesense-sl-38fc9.iam.gserviceaccount.com`
- **Client ID:** `111023829752281548723`

---

## 🚨 IMPORTANT SECURITY STEPS

### Step 1: Secure Your Service Account Key

1. **Move the file to your project:**
   ```bash
   # Create the resources directory if it doesn't exist
   mkdir -p D:\Project\stylesensecloud\spring-backend\src\main\resources
   
   # Move and rename the file
   move "C:\Users\Dilshan\Downloads\stylesense-sl-38fc9-firebase-adminsdk-fbsvc-f3a8b86940.json" "D:\Project\stylesensecloud\spring-backend\src\main\resources\firebase-service-account.json"
   ```

2. **Immediately add to .gitignore:**
   ```bash
   # Navigate to your project root
   cd D:\Project\stylesensecloud
   
   # Add to .gitignore
   echo "spring-backend/src/main/resources/firebase-service-account.json" >> .gitignore
   echo "**/*firebase-adminsdk*.json" >> .gitignore
   ```

---

## ⚙️ Updated Configuration Files

### 1. Updated application.yml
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

# Firebase Configuration (Updated with your project details)
firebase:
  project-id: stylesense-sl-38fc9
  service-account-key: classpath:firebase-service-account.json
  database-url: https://stylesense-sl-38fc9-default-rtdb.firebaseio.com/
  storage-bucket: stylesense-sl-38fc9.appspot.com

# AI Backend Configuration
ai-backend:
  base-url: http://localhost:5000
  endpoints:
    style-matcher: /api/agents/style-matcher
    discovery: /api/agents/discovery
    recommendations: /api/agents/recommendations

# CORS Configuration
cors:
  allowed-origins:
    - http://localhost:3000
    - http://localhost:19006  # Expo development server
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
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"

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

### 2. Updated .firebaserc
```json
{
  "projects": {
    "default": "stylesense-sl-38fc9"
  }
}
```

### 3. Firebase CLI Configuration
```bash
# Set your project as default
firebase use stylesense-sl-38fc9

# Verify project selection
firebase projects:list
```

---

## 🔧 Firebase Configuration Class (Updated)

```java
package com.stylesense.backend.config;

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

---

## 🧪 Firebase Connection Test

### Test Controller (Updated)
```java
package com.stylesense.backend.controller;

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

    @GetMapping("/firebase/info")
    public Map<String, Object> getFirebaseInfo() {
        return Map.of(
            "projectId", "stylesense-sl-38fc9",
            "serviceAccountEmail", "firebase-adminsdk-fbsvc@stylesense-sl-38fc9.iam.gserviceaccount.com",
            "databaseUrl", "https://stylesense-sl-38fc9-default-rtdb.firebaseio.com/",
            "storageBucket", "stylesense-sl-38fc9.appspot.com",
            "environment", "development"
        );
    }
}
```

---

## 🔥 Firebase Console URLs

### Access Your Firebase Project:
```
Main Console: https://console.firebase.google.com/project/stylesense-sl-38fc9

Authentication: https://console.firebase.google.com/project/stylesense-sl-38fc9/authentication

Firestore: https://console.firebase.google.com/project/stylesense-sl-38fc9/firestore

Storage: https://console.firebase.google.com/project/stylesense-sl-38fc9/storage

Analytics: https://console.firebase.google.com/project/stylesense-sl-38fc9/analytics
```

---

## 🚀 Quick Setup Commands

### 1. Set up Firebase CLI for your project:
```bash
# Navigate to your project
cd D:\Project\stylesensecloud

# Set Firebase project
firebase use stylesense-sl-38fc9

# Initialize Firebase services
firebase init firestore
firebase init storage

# Start emulators for development
firebase emulators:start
```

### 2. Update your firebase.json:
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

### 3. Start your Spring Boot application:
```bash
cd D:\Project\stylesensecloud\spring-backend
./mvnw spring-boot:run
```

### 4. Test Firebase connection:
```bash
# Test Firebase services
curl http://localhost:8080/api/test/firebase

# Get Firebase project info
curl http://localhost:8080/api/test/firebase/info
```

---

## 📊 Environment Variables (Production)

### For production deployment, use environment variables:
```env
FIREBASE_PROJECT_ID=stylesense-sl-38fc9
FIREBASE_DATABASE_URL=https://stylesense-sl-38fc9-default-rtdb.firebaseio.com/
FIREBASE_STORAGE_BUCKET=stylesense-sl-38fc9.appspot.com
SPRING_PROFILES_ACTIVE=prod
```

### Never commit these values:
- Service account private key
- Firebase project secrets
- Database URLs in public repositories

---

## ✅ Verification Checklist

- [ ] Service account key moved to `src/main/resources/firebase-service-account.json`
- [ ] File added to `.gitignore`
- [ ] Application configuration updated with project ID
- [ ] Firebase CLI configured for project `stylesense-sl-38fc9`
- [ ] Spring Boot Firebase configuration classes updated
- [ ] Test endpoints working
- [ ] Firebase console accessible
- [ ] Emulators running successfully

---

## 🎯 Next Steps

1. **Enable Firebase Authentication methods** in console
2. **Set up Firestore security rules** for your data model
3. **Configure Storage rules** for image uploads
4. **Implement authentication endpoints** in Spring Boot
5. **Create data models** for users, designers, and fashion items
6. **Start building core API endpoints**

Your Firebase setup is now complete and ready for StyleSense SL development!