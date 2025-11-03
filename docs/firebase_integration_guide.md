# Firebase Integration Guide for StyleSense SL Spring Backend

## 🔥 Firebase Services Overview

### Core Services for StyleSense SL:
1. **Firebase Authentication** - User management and security
2. **Firestore Database** - Real-time NoSQL database
3. **Firebase Storage** - Image and media file storage
4. **Firebase Analytics** - User behavior tracking
5. **Cloud Functions** - Serverless backend operations
6. **Firebase Messaging** - Push notifications

---

## 🚀 Step-by-Step Firebase Setup

### 1. Firebase Project Creation

#### 1.1 Create Firebase Project
```bash
# Visit: https://console.firebase.google.com
# Click "Create a project"
# Project name: "stylesense-sl"
# Enable Google Analytics: Optional
```

#### 1.2 Enable Required Services
```bash
# In Firebase Console:
1. Authentication → Sign-in method → Enable Email/Password
2. Firestore Database → Create database → Start in production mode
3. Storage → Get started → Start in production mode
4. Analytics → Enable (if desired)
```

#### 1.3 Generate Service Account
```bash
# Project Settings → Service Accounts → Generate private key
# Download JSON file → Save as firebase-service-account.json
# Place in src/main/resources/ (add to .gitignore)
```

### 2. Spring Boot Firebase Configuration

#### 2.1 Maven Dependencies
```xml
<dependencies>
    <!-- Firebase Admin SDK -->
    <dependency>
        <groupId>com.google.firebase</groupId>
        <artifactId>firebase-admin</artifactId>
        <version>9.2.0</version>
    </dependency>
    
    <!-- Google Cloud Firestore -->
    <dependency>
        <groupId>com.google.cloud</groupId>
        <artifactId>google-cloud-firestore</artifactId>
    </dependency>
    
    <!-- Google Cloud Storage -->
    <dependency>
        <groupId>com.google.cloud</groupId>
        <artifactId>google-cloud-storage</artifactId>
    </dependency>
    
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
</dependencies>
```

#### 2.2 Application Configuration
```yaml
# application.yml
firebase:
  service-account-key: classpath:firebase-service-account.json
  project-id: stylesense-sl
  database-url: https://stylesense-sl-default-rtdb.firebaseio.com
  storage-bucket: stylesense-sl.appspot.com

spring:
  application:
    name: stylesense-backend
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=1000,expireAfterWrite=10m

server:
  port: 8080
```

---

## 📊 Firestore Database Structure

### Collection Design for StyleSense SL:

```javascript
// Firestore Database Structure
stylesense-sl/
├── users/
│   └── {userId}/
│       ├── profile: {
│           name: string,
│           email: string,
│           location: geopoint,
│           joinDate: timestamp,
│           avatar: string
│       }
│       ├── preferences: {
│           styleCategories: array,
│           bodyType: string,
│           colorPreferences: array,
│           priceRange: object,
│           sizePreferences: object
│       }
│       ├── interactions/ (subcollection)
│       │   └── {interactionId}: {
│               itemId: string,
│               type: string, // "like", "save", "view"
│               timestamp: timestamp,
│               context: object
│           }
│       └── savedItems/ (subcollection)
│           └── {itemId}: {
│                   savedDate: timestamp,
│                   notes: string,
│                   tags: array
│               }
│
├── designers/
│   └── {designerId}/
│       ├── profile: {
│           name: string,
│           bio: string,
│           location: geopoint,
│           contact: object,
│           socialMedia: object,
│           joinDate: timestamp
│       }
│       ├── verification: {
│           status: string, // "pending", "verified", "rejected"
│           documents: array,
│           reviewDate: timestamp,
│           reviewerId: string
│       }
│       ├── specialties: array, // ["bohemian", "modern", "traditional"]
│       ├── metrics: {
│           followers: number,
│           totalViews: number,
│           totalLikes: number,
│           rating: number
│       }
│       └── items/ (subcollection)
│           └── {itemId}: reference to fashionItems/{itemId}
│
├── fashionItems/
│   └── {itemId}/
│       ├── basic: {
│           name: string,
│           description: string,
│           category: string,
│           tags: array,
│           season: string,
│           occasion: array
│       }
│       ├── media: {
│           images: array, // URLs to Firebase Storage
│           primaryImage: string,
│           videos: array
│       }
│       ├── pricing: {
│           min: number,
│           max: number,
│           currency: string,
│           discounts: array
│       }
│       ├── designer: {
│           designerId: string,
│           designerName: string,
│           designerLocation: geopoint
│       }
│       ├── location: {
│           city: string,
│           region: string,
│           coordinates: geopoint,
│           availability: string
│       }
│       ├── specifications: {
│           sizes: array,
│           colors: array,
│           materials: array,
│           careInstructions: string
│       }
│       └── metadata: {
│           createdAt: timestamp,
│           updatedAt: timestamp,
│           status: string, // "active", "inactive", "soldout"
│           views: number,
│           likes: number,
│           saves: number
│       }
│
├── recommendations/
│   └── {userId}/
│       ├── daily/
│       │   └── {date}: {
│               items: array,
│               generatedAt: timestamp,
│               algorithm: string,
│               feedback: object,
│               viewCount: number
│           }
│       ├── outfits/
│       │   └── {outfitId}: {
│               items: array,
│               occasion: string,
│               season: string,
│               createdAt: timestamp,
│               feedback: object,
│               userRating: number
│           }
│       └── trending/
│           └── {region}: {
│                   items: array,
│                   period: string,
│                   popularity: number,
│                   updatedAt: timestamp
│               }
│
└── analytics/
    ├── userBehavior/
    │   └── {sessionId}: {
    │           userId: string,
    │           actions: array,
    │           duration: number,
    │           device: object,
    │           timestamp: timestamp
    │       }
    ├── itemPopularity/
    │   └── {itemId}: {
    │           views: number,
    │           likes: number,
    │           saves: number,
    │           shares: number,
    │           conversionRate: number,
    │           lastUpdated: timestamp
    │       }
    └── designerMetrics/
        └── {designerId}: {
                followers: number,
                engagement: object,
                revenue: object,
                topItems: array,
                growth: object,
                lastUpdated: timestamp
            }
```

---

## 🔐 Firebase Security Rules

### Firestore Security Rules:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    function isDesigner(designerId) {
      return request.auth.uid == designerId;
    }
    
    function hasRole(role) {
      return request.auth.token.role == role;
    }
    
    // Users collection
    match /users/{userId} {
      allow read, write: if isAuthenticated() && isOwner(userId);
      
      // User interactions subcollection
      match /interactions/{interactionId} {
        allow read, write: if isAuthenticated() && isOwner(userId);
      }
      
      // User saved items subcollection
      match /savedItems/{itemId} {
        allow read, write: if isAuthenticated() && isOwner(userId);
      }
    }
    
    // Designers collection
    match /designers/{designerId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && 
                     (isDesigner(designerId) || hasRole('admin'));
      
      // Designer items subcollection
      match /items/{itemId} {
        allow read: if isAuthenticated();
        allow write: if isAuthenticated() && isDesigner(designerId);
      }
    }
    
    // Fashion items collection
    match /fashionItems/{itemId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated() && 
                      request.auth.uid == request.resource.data.designer.designerId;
      allow update: if isAuthenticated() && 
                      request.auth.uid == resource.data.designer.designerId;
      allow delete: if isAuthenticated() && 
                      (request.auth.uid == resource.data.designer.designerId || 
                       hasRole('admin'));
    }
    
    // Recommendations collection
    match /recommendations/{userId}/{document=**} {
      allow read, write: if isAuthenticated() && isOwner(userId);
    }
    
    // Analytics collection (admin only for writes)
    match /analytics/{document=**} {
      allow read: if isAuthenticated() && hasRole('admin');
      allow write: if hasRole('system') || hasRole('admin');
    }
  }
}
```

### Firebase Storage Security Rules:
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    
    // User profile images
    match /users/{userId}/profile/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Designer portfolio images
    match /designers/{designerId}/portfolio/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == designerId;
    }
    
    // Fashion item images
    match /fashionItems/{itemId}/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
                    request.auth.uid in resource.metadata.editors;
    }
    
    // Temporary uploads (auto-delete after 24 hours)
    match /temp/{userId}/{allPaths=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

---

## 🔧 Java Implementation Examples

### Firebase Configuration Class:
```java
@Configuration
@EnableConfigurationProperties(FirebaseProperties.class)
public class FirebaseConfig {
    
    @Bean
    public FirebaseApp firebaseApp(FirebaseProperties properties) throws IOException {
        FileInputStream serviceAccount = new FileInputStream(
            properties.getServiceAccountKey()
        );
        
        FirebaseOptions options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .setDatabaseUrl(properties.getDatabaseUrl())
            .setStorageBucket(properties.getStorageBucket())
            .build();
            
        return FirebaseApp.initializeApp(options);
    }
    
    @Bean
    public Firestore firestore() {
        return FirestoreClient.getFirestore();
    }
    
    @Bean
    public Storage storage() {
        return StorageClient.getInstance().bucket();
    }
}
```

### Firestore Service Implementation:
```java
@Service
public class FirestoreService {
    
    private final Firestore firestore;
    
    public FirestoreService(Firestore firestore) {
        this.firestore = firestore;
    }
    
    // Generic CRUD operations
    public <T> CompletableFuture<T> getDocument(String collection, String id, Class<T> clazz) {
        return firestore.collection(collection)
            .document(id)
            .get()
            .toCompletableFuture()
            .thenApply(doc -> doc.toObject(clazz));
    }
    
    public CompletableFuture<WriteResult> saveDocument(String collection, String id, Object data) {
        return firestore.collection(collection)
            .document(id)
            .set(data)
            .toCompletableFuture();
    }
    
    // Real-time listeners
    public ListenerRegistration addRealtimeListener(String collection, String id, 
                                                   EventListener<DocumentSnapshot> listener) {
        return firestore.collection(collection)
            .document(id)
            .addSnapshotListener(listener);
    }
}
```

---

## 📱 Authentication Flow

### Firebase Token Verification:
```java
@Component
public class FirebaseTokenVerifier {
    
    public DecodedIdToken verifyToken(String idToken) throws FirebaseAuthException {
        return FirebaseAuth.getInstance().verifyIdToken(idToken);
    }
    
    public String getUserId(String idToken) throws FirebaseAuthException {
        DecodedIdToken decodedToken = verifyToken(idToken);
        return decodedToken.getUid();
    }
    
    public Map<String, Object> getUserClaims(String idToken) throws FirebaseAuthException {
        DecodedIdToken decodedToken = verifyToken(idToken);
        return decodedToken.getClaims();
    }
}
```

---

## 🚀 Development Workflow

### 1. Local Development Setup:
```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login to Firebase
firebase login

# Initialize Firebase in project
firebase init

# Start Firebase emulators for local development
firebase emulators:start --only firestore,auth,storage
```

### 2. Testing Strategy:
```java
@TestPropertySource(properties = {
    "firebase.emulator.host=localhost:8080",
    "firebase.emulator.auth.host=localhost:9099"
})
@SpringBootTest
class FirebaseServiceTest {
    // Test implementations with Firebase emulators
}
```

### 3. Deployment Process:
```bash
# Deploy Firestore rules
firebase deploy --only firestore:rules

# Deploy Storage rules  
firebase deploy --only storage

# Deploy Cloud Functions (if used)
firebase deploy --only functions
```

This Firebase integration provides a robust, scalable foundation for your StyleSense SL backend with real-time data synchronization, secure authentication, and efficient media storage.