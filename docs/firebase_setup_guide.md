# Firebase Setup Guide for StyleSense SL Spring Backend

## 🎯 Overview
This guide provides detailed step-by-step instructions to set up Firebase for your StyleSense SL Spring Backend, including all necessary services and configurations.

---

## 📋 Prerequisites

### Required Tools:
- **Google Account** (Gmail account)
- **Node.js** (v16+ for Firebase CLI)
- **Java 17+** (for Spring Boot)
- **IDE** (IntelliJ IDEA, VS Code, etc.)
- **Git** (for version control)

### Knowledge Requirements:
- Basic understanding of Google Cloud Platform
- Spring Boot application development
- JSON configuration files

---

## 🚀 Step 1: Firebase Project Creation

### 1.1 Create Firebase Project

1. **Navigate to Firebase Console:**
   ```
   Open browser and go to: https://console.firebase.google.com
   ```

2. **Create New Project:**
   ```
   Click "Create a project" or "Add project"
   ```

3. **Project Configuration:**
   ```
   Project Name: stylesense-sl
   Project ID: stylesense-sl-[unique-id] (auto-generated)
   Location: Choose your preferred region (e.g., us-central1)
   ```

4. **Google Analytics (Optional):**
   ```
   ✅ Enable Google Analytics for this project
   Choose Analytics location: Your country
   Accept terms and create project
   ```

5. **Wait for Project Creation:**
   ```
   Firebase will create your project (takes 1-2 minutes)
   Click "Continue" when ready
   ```

### 1.2 Project Settings Configuration

1. **Access Project Settings:**
   ```
   Click the gear icon ⚙️ next to "Project Overview"
   Select "Project settings"
   ```

2. **General Tab Configuration:**
   ```
   Project name: StyleSense SL
   Project ID: stylesense-sl-[unique-id] (read-only)
   Web API Key: [Copy this for later use]
   Support email: your-email@gmail.com
   ```

3. **Usage and Billing:**
   ```
   Navigate to "Usage and billing" tab
   Choose "Blaze" plan (Pay as you go) for production features
   Note: You can start with Spark (free) plan for development
   ```

---

## 🔥 Step 2: Enable Firebase Services

### 2.1 Enable Authentication

1. **Navigate to Authentication:**
   ```
   Left sidebar → Build → Authentication
   Click "Get started"
   ```

2. **Configure Sign-in Methods:**
   ```
   Click "Sign-in method" tab
   
   Enable Email/Password:
   - Click "Email/Password"
   - Toggle "Enable" to ON
   - Toggle "Email link (passwordless sign-in)" to OFF (for now)
   - Click "Save"
   
   Enable Google Sign-in (Optional):
   - Click "Google"
   - Toggle "Enable" to ON
   - Project support email: your-email@gmail.com
   - Click "Save"
   ```

3. **Configure Authorized Domains:**
   ```
   Scroll down to "Authorized domains"
   Default domains should include:
   - localhost (for development)
   - your-project-id.web.app
   - your-project-id.firebaseapp.com
   
   Add custom domains when deploying to production
   ```

### 2.2 Enable Firestore Database

1. **Navigate to Firestore:**
   ```
   Left sidebar → Build → Firestore Database
   Click "Create database"
   ```

2. **Security Rules Setup:**
   ```
   Choose "Start in production mode"
   (We'll configure custom rules later)
   Click "Next"
   ```

3. **Select Location:**
   ```
   Choose location closest to your users:
   - For Sri Lanka: asia-south1 (Mumbai) or asia-southeast1 (Singapore)
   - For global: us-central1 (Iowa)
   Click "Enable"
   ```

4. **Wait for Database Creation:**
   ```
   Firestore database creation takes 2-3 minutes
   You'll see the Firestore console when ready
   ```

### 2.3 Enable Cloud Storage

1. **Navigate to Storage:**
   ```
   Left sidebar → Build → Storage
   Click "Get started"
   ```

2. **Security Rules:**
   ```
   Choose "Start in production mode"
   Click "Next"
   ```

3. **Storage Location:**
   ```
   Choose the same location as Firestore:
   - For Sri Lanka: asia-south1 or asia-southeast1
   Click "Done"
   ```

4. **Storage Bucket Configuration:**
   ```
   Your default bucket will be:
   gs://stylesense-sl-[unique-id].appspot.com
   ```

### 2.4 Enable Analytics (Optional)

1. **Navigate to Analytics:**
   ```
   Left sidebar → Engage → Analytics
   Should already be enabled if selected during project creation
   ```

2. **Analytics Configuration:**
   ```
   Default events are automatically tracked
   Custom events can be added later through the SDK
   ```

---

## 🔑 Step 3: Generate Service Account for Spring Boot

### 3.1 Create Service Account

1. **Navigate to Service Accounts:**
   ```
   Project Settings (⚙️) → Service accounts tab
   ```

2. **Generate Private Key:**
   ```
   Click "Generate new private key"
   A popup will appear warning about key security
   Click "Generate key"
   ```

3. **Download JSON File:**
   ```
   A JSON file will be downloaded automatically
   Filename: stylesense-sl-[unique-id]-firebase-adminsdk-[hash].json
   ```

4. **Secure the Key File:**
   ```
   ⚠️ IMPORTANT SECURITY STEPS:
   1. Rename file to: firebase-service-account.json
   2. Move to your project's src/main/resources/ folder
   3. Add to .gitignore immediately:
      echo "src/main/resources/firebase-service-account.json" >> .gitignore
   ```

### 3.2 Service Account Permissions

1. **Verify Permissions:**
   ```
   Go to Google Cloud Console: https://console.cloud.google.com
   Select your project: stylesense-sl-[unique-id]
   Navigate to IAM & Admin → Service Accounts
   ```

2. **Default Permissions (Should Already Have):**
   ```
   - Firebase Admin SDK Administrator Service Agent
   - Firebase Service Management Service Agent
   - Firebase Rules System
   ```

---

## ⚙️ Step 4: Firebase CLI Setup

### 4.1 Install Firebase CLI

1. **Install Node.js:**
   ```bash
   # Download from: https://nodejs.org/
   # Verify installation:
   node --version  # Should show v16+ 
   npm --version   # Should show npm version
   ```

2. **Install Firebase CLI:**
   ```bash
   # Global installation:
   npm install -g firebase-tools
   
   # Verify installation:
   firebase --version
   ```

### 4.2 Firebase Login and Project Setup

1. **Login to Firebase:**
   ```bash
   firebase login
   # This will open browser for Google authentication
   # Select your Google account and authorize
   ```

2. **Navigate to Your Project Directory:**
   ```bash
   cd d:\Project\stylesensecloud
   ```

3. **Initialize Firebase:**
   ```bash
   firebase init
   ```

4. **Firebase Init Configuration:**
   ```
   ? Which Firebase features do you want to set up?
   ✅ Firestore: Configure security rules and indexes
   ✅ Storage: Configure security rules  
   ❌ Functions: Configure a Cloud Functions directory
   ❌ Hosting: Configure files for Firebase Hosting
   ✅ Emulators: Set up local emulators
   
   ? Please select an option:
   ► Use an existing project
   
   ? Select a default Firebase project:
   ► stylesense-sl-[unique-id] (StyleSense SL)
   
   ? What file should be used for Firestore Rules?
   ► firestore.rules
   
   ? What file should be used for Firestore indexes?
   ► firestore.indexes.json
   
   ? What file should be used for Storage Rules?
   ► storage.rules
   
   ? Which Firebase emulators do you want to set up?
   ✅ Authentication Emulator
   ✅ Firestore Emulator
   ✅ Storage Emulator
   
   ? Which port do you want to use for the auth emulator?
   ► 9099
   
   ? Which port do you want to use for the firestore emulator?
   ► 8080
   
   ? Which port do you want to use for the storage emulator?
   ► 9199
   
   ? Would you like to enable the Emulator UI?
   ► Yes
   
   ? Which port do you want to use for the Emulator UI?
   ► 4000
   
   ? Would you like to download the emulators now?
   ► Yes
   ```

---

## 📁 Step 5: Project Structure Setup

### 5.1 Create Firebase Configuration Files

1. **Create firebase.json (should be auto-created):**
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

2. **Create .firebaserc:**
   ```json
   {
     "projects": {
       "default": "stylesense-sl-[your-unique-id]"
     }
   }
   ```

### 5.2 Create Security Rules Files

1. **Create firestore.rules:**
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       // Allow read/write access on all documents to any user signed in to the application
       match /{document=**} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```

2. **Create storage.rules:**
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

3. **Create firestore.indexes.json:**
   ```json
   {
     "indexes": [],
     "fieldOverrides": []
   }
   ```

---

## 🏗️ Step 6: Spring Boot Configuration

### 6.1 Add Firebase Dependencies to pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.stylesense</groupId>
    <artifactId>backend</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>
    
    <name>StyleSense Backend</name>
    <description>Backend service for StyleSense SL</description>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>
    
    <properties>
        <java.version>17</java.version>
        <firebase.version>9.2.0</firebase.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-cache</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- Firebase Dependencies -->
        <dependency>
            <groupId>com.google.firebase</groupId>
            <artifactId>firebase-admin</artifactId>
            <version>${firebase.version}</version>
        </dependency>
        
        <!-- Google Cloud Dependencies -->
        <dependency>
            <groupId>com.google.cloud</groupId>
            <artifactId>google-cloud-firestore</artifactId>
        </dependency>
        
        <dependency>
            <groupId>com.google.cloud</groupId>
            <artifactId>google-cloud-storage</artifactId>
        </dependency>
        
        <!-- Utilities -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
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
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 6.2 Create Application Configuration

1. **Create application.yml:**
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
     project-id: stylesense-sl-[your-unique-id]
     service-account-key: classpath:firebase-service-account.json
     database-url: https://stylesense-sl-[your-unique-id]-default-rtdb.firebaseio.com/
     storage-bucket: stylesense-sl-[your-unique-id].appspot.com
   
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

2. **Create application-dev.yml:**
   ```yaml
   # Development Profile Configuration
   spring:
     profiles:
       active: dev
   
   # Firebase Emulator Configuration (for local development)
   firebase:
     emulator:
       enabled: true
       auth:
         host: localhost:9099
       firestore:
         host: localhost:8080
       storage:
         host: localhost:9199
   
   # Development Logging
   logging:
     level:
       root: INFO
       com.stylesense: DEBUG
       org.springframework.web: DEBUG
   
   # Development CORS (more permissive)
   cors:
     allowed-origins: "*"
   ```

3. **Create application-prod.yml:**
   ```yaml
   # Production Profile Configuration
   spring:
     profiles:
       active: prod
   
   # Production Firebase Configuration
   firebase:
     emulator:
       enabled: false
   
   # Production Logging
   logging:
     level:
       root: WARN
       com.stylesense: INFO
     file:
       name: logs/stylesense-backend.log
   
   # Production CORS (restrictive)
   cors:
     allowed-origins:
       - https://yourdomain.com
       - https://your-app.web.app
   ```

---

## 🔧 Step 7: Firebase Configuration Classes

### 7.1 Create Firebase Configuration Class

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
import java.io.FileInputStream;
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
                log.info("Firebase initialized successfully");
            }
        } catch (IOException e) {
            log.error("Failed to initialize Firebase", e);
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

### 7.2 Create Firebase Properties Class

```java
package com.stylesense.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "firebase")
public class FirebaseProperties {
    private String projectId;
    private String serviceAccountKey;
    private String databaseUrl;
    private String storageBucket;
    
    private Emulator emulator = new Emulator();
    
    @Data
    public static class Emulator {
        private boolean enabled = false;
        private Auth auth = new Auth();
        private Firestore firestore = new Firestore();
        private Storage storage = new Storage();
        
        @Data
        public static class Auth {
            private String host = "localhost:9099";
        }
        
        @Data
        public static class Firestore {
            private String host = "localhost:8080";
        }
        
        @Data
        public static class Storage {
            private String host = "localhost:9199";
        }
    }
}
```

---

## 🧪 Step 8: Testing Firebase Setup

### 8.1 Start Firebase Emulators

```bash
# Navigate to project directory
cd d:\Project\stylesensecloud

# Start all emulators
firebase emulators:start

# Or start specific emulators
firebase emulators:start --only auth,firestore,storage
```

### 8.2 Create Test Controller

```java
package com.stylesense.backend.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.Firestore;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    private final FirebaseAuth firebaseAuth;
    private final Firestore firestore;

    @GetMapping("/firebase")
    public Map<String, Object> testFirebase() throws ExecutionException, InterruptedException {
        // Test Firestore connection
        var testDoc = firestore.collection("test").document("connection");
        testDoc.set(Map.of(
            "timestamp", System.currentTimeMillis(),
            "status", "connected"
        )).get();

        return Map.of(
            "firebaseAuth", firebaseAuth != null ? "Connected" : "Failed",
            "firestore", "Connected and tested",
            "timestamp", System.currentTimeMillis()
        );
    }
}
```

### 8.3 Run and Test

1. **Start Spring Boot Application:**
   ```bash
   # In your project directory
   ./mvnw spring-boot:run
   
   # Or if using Gradle
   ./gradlew bootRun
   ```

2. **Test Firebase Connection:**
   ```bash
   # Test endpoint
   curl http://localhost:8080/api/test/firebase
   
   # Expected response:
   {
     "firebaseAuth": "Connected",
     "firestore": "Connected and tested",
     "timestamp": 1699000000000
   }
   ```

3. **Access Firebase Emulator UI:**
   ```
   Open browser: http://localhost:4000
   You should see the Firebase Emulator Suite UI
   ```

---

## 🔒 Step 9: Security Configuration

### 9.1 Update .gitignore

```gitignore
# Firebase
src/main/resources/firebase-service-account.json
firebase-debug.log
ui-debug.log

# Firebase Emulator Data
.firebase/
firebase.json.backup

# Logs
logs/
*.log

# Compiled class files
target/
*.class

# IDE files
.idea/
*.iml
.vscode/

# OS files
.DS_Store
Thumbs.db
```

### 9.2 Environment Variables Setup

1. **For Production (Create .env file):**
   ```env
   FIREBASE_PROJECT_ID=stylesense-sl-[your-unique-id]
   FIREBASE_DATABASE_URL=https://stylesense-sl-[your-unique-id]-default-rtdb.firebaseio.com/
   FIREBASE_STORAGE_BUCKET=stylesense-sl-[your-unique-id].appspot.com
   SPRING_PROFILES_ACTIVE=prod
   ```

2. **For Development:**
   ```env
   FIREBASE_PROJECT_ID=stylesense-sl-[your-unique-id]
   FIREBASE_DATABASE_URL=https://stylesense-sl-[your-unique-id]-default-rtdb.firebaseio.com/
   FIREBASE_STORAGE_BUCKET=stylesense-sl-[your-unique-id].appspot.com
   SPRING_PROFILES_ACTIVE=dev
   ```

---

## 📊 Step 10: Verification Checklist

### ✅ Firebase Project Setup
- [ ] Firebase project created successfully
- [ ] Authentication enabled with Email/Password
- [ ] Firestore database created and accessible
- [ ] Cloud Storage enabled and configured
- [ ] Service account key downloaded and secured

### ✅ Local Development Setup
- [ ] Firebase CLI installed and logged in
- [ ] Firebase emulators configured and running
- [ ] Project initialized with Firebase features
- [ ] Security rules files created

### ✅ Spring Boot Integration
- [ ] Maven dependencies added correctly
- [ ] Application configuration files created
- [ ] Firebase configuration classes implemented
- [ ] Service account key secured in resources
- [ ] Test endpoint working and connecting to Firebase

### ✅ Security Measures
- [ ] Service account key added to .gitignore
- [ ] Environment variables configured
- [ ] Security rules implemented
- [ ] CORS configuration set up properly

---

## 🎯 Next Steps

1. **Implement Authentication Service** using Firebase Auth
2. **Create Firestore repositories** for data operations
3. **Set up Firebase Storage** for image uploads
4. **Configure security rules** specific to your app requirements
5. **Start building core API endpoints** for your application

## 🆘 Troubleshooting

### Common Issues:

1. **"Default FirebaseApp is not initialized":**
   ```
   Solution: Check that firebase-service-account.json is in resources folder
   and Firebase configuration class is properly annotated
   ```

2. **Permission Denied in Firestore:**
   ```
   Solution: Update firestore.rules to allow authenticated users
   ```

3. **Emulator Connection Failed:**
   ```
   Solution: Ensure emulators are running on correct ports
   Check firebase.json configuration
   ```

4. **Maven Build Failures:**
   ```
   Solution: Verify Java version (17+) and Maven dependencies
   Run: mvn clean install
   ```

Your Firebase setup is now complete and ready for StyleSense SL backend development!