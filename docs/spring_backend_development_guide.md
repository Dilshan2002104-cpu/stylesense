# StyleSense SL - Spring Backend Development Guide

## 📋 Overview
This guide provides a step-by-step approach to develop the Spring Backend for StyleSense SL with **Firebase integration**, following the multi-agent architecture pattern from the Multiagenetic Healthcare reference project.

## 🎯 Backend Role in Architecture with Firebase
```
React Native App → Spring Backend → Python AI Agents
                ↓               ↓
            Firebase Services  Local Cache/Processing
```

**Spring Backend Responsibilities:**
- API Gateway and orchestration
- Business logic coordination  
- Firebase integration and data synchronization
- Authentication validation (Firebase Auth)
- Agent coordination and communication
- Data validation and transformation
- Real-time data processing and caching

**Firebase Services Integration:**
- **Authentication:** User management and JWT validation
- **Firestore:** Real-time database for user data and preferences
- **Storage:** Image and media file storage
- **Cloud Functions:** Serverless backend operations
- **Analytics:** User behavior tracking
- **Push Notifications:** User engagement

---

## 🚀 Step 1: Project Setup & Structure

### 1.1 Initialize Spring Boot Project
- Use Spring Initializr (start.spring.io) or IDE
- **Java Version:** 17 or 21
- **Spring Boot Version:** 3.2.x or latest stable
- **Packaging:** JAR
- **Build Tool:** Maven or Gradle

### 1.2 Required Dependencies
```
Core Dependencies:
- Spring Web
- Spring Boot DevTools
- Validation
- Spring Cache (for Firebase data caching)

Firebase Integration:
- Firebase Admin SDK for Java
- Firebase Auth
- Firestore SDK
- Firebase Storage SDK

Communication:
- WebClient (for AI backend communication)
- Jackson (JSON processing)

Utilities:
- Lombok (code generation)
- SpringDoc OpenAPI (API documentation)
- Spring Boot Actuator (monitoring)
```

### 1.3 Firebase Configuration Dependencies (Maven)
```xml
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
```

### 1.4 Project Structure with Firebase Integration
```
spring-backend/
├── src/main/java/com/stylesense/backend/
│   ├── SpringBackendApplication.java
│   ├── config/
│   │   ├── FirebaseConfig.java
│   │   ├── SecurityConfig.java
│   │   ├── WebConfig.java
│   │   └── CacheConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── FashionController.java
│   │   ├── DesignerController.java
│   │   └── RecommendationController.java
│   ├── service/
│   │   ├── firebase/
│   │   │   ├── FirebaseAuthService.java
│   │   │   ├── FirestoreService.java
│   │   │   └── FirebaseStorageService.java
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── FashionService.java
│   │   ├── DesignerService.java
│   │   ├── RecommendationService.java
│   │   └── AgentOrchestrator.java
│   ├── repository/
│   │   ├── firebase/
│   │   │   ├── FirebaseUserRepository.java
│   │   │   ├── FirebaseFashionRepository.java
│   │   │   └── FirebaseDesignerRepository.java
│   │   └── cache/
│   │       ├── CacheUserRepository.java
│   │       └── CacheFashionRepository.java
│   ├── model/
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── FashionItem.java
│   │   │   ├── Designer.java
│   │   │   └── UserPreference.java
│   │   ├── dto/
│   │   │   ├── UserDTO.java
│   │   │   ├── FashionItemDTO.java
│   │   │   └── RecommendationDTO.java
│   │   ├── request/
│   │   │   ├── StyleQuizRequest.java
│   │   │   └── PreferenceRequest.java
│   │   └── firebase/
│   │       ├── FirebaseUser.java
│   │       └── FirebaseDocument.java
│   ├── agent/
│   │   ├── AgentClient.java
│   │   ├── StyleMatcherClient.java
│   │   ├── DiscoveryClient.java
│   │   └── RecommendationClient.java
│   ├── security/
│   │   ├── FirebaseAuthenticationFilter.java
│   │   ├── FirebaseTokenVerifier.java
│   │   └── CustomUserDetails.java
│   └── exception/
│       ├── GlobalExceptionHandler.java
│       ├── FirebaseException.java
│       └── AgentCommunicationException.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   ├── firebase-service-account.json (gitignored)
│   └── static/
└── src/test/java/
    └── com/stylesense/backend/
        ├── controller/
        ├── service/
        ├── firebase/
        └── integration/
```

---

## 🔧 Step 2: Firebase & Configuration Setup

### 2.1 Firebase Project Setup
1. **Create Firebase Project**
   - Go to Firebase Console (console.firebase.google.com)
   - Create new project "stylesense-sl"
   - Enable Google Analytics (optional)

2. **Enable Firebase Services**
   - **Authentication:** Enable Email/Password and Google Sign-in
   - **Firestore Database:** Create in production mode
   - **Storage:** Enable for image uploads
   - **Analytics:** Configure for user tracking

3. **Generate Service Account Key**
   - Go to Project Settings → Service Accounts
   - Generate private key (JSON file)
   - Save as `firebase-service-account.json` in resources folder
   - **Important:** Add to .gitignore for security

### 2.2 Application Configuration (application.yml)
```yaml
# Core Spring Configuration
server:
  port: 8080

spring:
  application:
    name: stylesense-backend
  
  # Cache Configuration
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=1000,expireAfterWrite=10m

# Firebase Configuration
firebase:
  service-account-key: classpath:firebase-service-account.json
  database-url: https://stylesense-sl-default-rtdb.firebaseio.com
  project-id: stylesense-sl
  storage-bucket: stylesense-sl.appspot.com

# AI Backend URLs
ai-backend:
  base-url: http://localhost:5000
  endpoints:
    style-matcher: /api/agents/style-matcher
    discovery: /api/agents/discovery
    recommendations: /api/agents/recommendations

# Security
security:
  jwt:
    secret: ${JWT_SECRET:default-secret-change-in-production}
    expiration: 86400000 # 24 hours

# CORS Configuration
cors:
  allowed-origins: 
    - http://localhost:3000
    - http://localhost:19006  # Expo development
  allowed-methods: GET,POST,PUT,DELETE,OPTIONS
  allowed-headers: "*"
  allow-credentials: true
```

### 2.3 Firebase Configuration Class
- Initialize Firebase Admin SDK
- Configure Firestore database connection
- Set up Firebase Storage
- Configure authentication verification

### 2.4 Security Configuration with Firebase
- Firebase token verification filter
- Custom authentication entry point
- JWT token validation
- CORS policy configuration
- Rate limiting setup

### 2.5 Caching Configuration
- Caffeine cache for frequently accessed data
- Firebase data caching strategy
- Cache eviction policies
- Performance optimization

---

## 📊 Step 3: Firebase Database Design & Models

### 3.1 Firestore Collection Structure

#### Primary Collections:
```
users/
├── {userId}/
│   ├── profile: {name, email, location, joinDate}
│   ├── preferences: {styleCategories, bodyType, colorPrefs}
│   ├── interactions/
│   │   └── {interactionId}: {itemId, type, timestamp}
│   └── savedItems/
│       └── {itemId}: {savedDate, notes}

designers/
├── {designerId}/
│   ├── profile: {name, bio, location, contact}
│   ├── verification: {status, documents, reviewDate}
│   ├── specialties: [styleCategories]
│   └── items/
│       └── {itemId}: {name, description, images, price}

fashionItems/
├── {itemId}/
│   ├── basic: {name, description, category, tags}
│   ├── media: {images[], primaryImage}
│   ├── pricing: {min, max, currency}
│   ├── designer: {designerId, designerName}
│   ├── location: {city, region, coordinates}
│   └── metadata: {createdAt, updatedAt, status}

recommendations/
├── {userId}/
│   ├── daily/
│   │   └── {date}: {items[], generatedAt, feedback}
│   ├── outfits/
│   │   └── {outfitId}: {items[], occasion, feedback}
│   └── trending/
│       └── {date}: {items[], region, popularity}

analytics/
├── userBehavior/
│   └── {sessionId}: {userId, actions[], duration}
├── itemPopularity/
│   └── {itemId}: {views, likes, saves, shares}
└── designerMetrics/
    └── {designerId}: {followers, engagement, sales}
```

### 3.2 Firebase Document Models (Java)

#### User Document Model:
```java
@Document
public class FirebaseUser {
    private String userId;
    private UserProfile profile;
    private UserPreferences preferences;
    private Map<String, Object> metadata;
    // Getters, setters, constructors
}
```

#### Designer Document Model:
```java
@Document  
public class FirebaseDesigner {
    private String designerId;
    private DesignerProfile profile;
    private List<String> specialties;
    private VerificationStatus verification;
    private ContactInfo contact;
    // Getters, setters, constructors
}
```

#### Fashion Item Document Model:
```java
@Document
public class FirebaseFashionItem {
    private String itemId;
    private ItemBasicInfo basic;
    private List<String> images;
    private PriceRange pricing;
    private String designerId;
    private Location location;
    private Timestamp createdAt;
    // Getters, setters, constructors
}
```

### 3.3 Repository Layer with Firebase

#### Firebase User Repository:
- CRUD operations for user documents
- Real-time listeners for profile changes
- Batch operations for preferences
- Query optimization for user searches

#### Firebase Fashion Repository:
- Item catalog management
- Real-time inventory updates
- Geographic queries for nearby items
- Category and tag-based filtering

#### Firebase Designer Repository:
- Designer profile management
- Verification status tracking
- Portfolio and collection queries
- Location-based discovery

### 3.4 Data Synchronization Strategy
- **Real-time sync** for critical user data
- **Batch updates** for analytics and metrics
- **Offline caching** for mobile app support
- **Conflict resolution** for concurrent updates

### 3.5 Security Rules (Firestore)
```javascript
// Basic security rules structure
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can read/write their own data
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Public read access to designers and fashion items
    match /designers/{designerId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
                     request.auth.uid == resource.data.ownerId;
    }
    
    match /fashionItems/{itemId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
                     request.auth.uid in resource.data.editors;
    }
  }
}
```

---

## 🎮 Step 4: API Controller Layer with Firebase Integration

### 4.1 Authentication Controller (Firebase Auth)
- **POST /api/auth/register** - Create Firebase user account
- **POST /api/auth/login** - Firebase authentication (handled by frontend)
- **POST /api/auth/verify-token** - Verify Firebase ID token
- **POST /api/auth/refresh** - Refresh Firebase token
- **DELETE /api/auth/logout** - Clear session and revoke tokens

### 4.2 User Controller (Firestore Integration)
- **GET /api/users/profile** - Get user profile from Firestore
- **PUT /api/users/profile** - Update user profile in Firestore
- **POST /api/users/style-quiz** - Save style preferences to Firestore
- **GET /api/users/preferences** - Get user preferences from Firestore
- **GET /api/users/interactions** - Get user interaction history
- **POST /api/users/interactions** - Track user interactions (likes, saves)

### 4.3 Fashion Controller (Real-time Data)
- **GET /api/fashion/feed** - Personalized fashion feed (cached + real-time)
- **GET /api/fashion/items/{id}** - Get item details from Firestore
- **POST /api/fashion/items/{id}/like** - Update like status in real-time
- **POST /api/fashion/items/{id}/save** - Save item to user collection
- **GET /api/fashion/categories** - Get style categories (cached)
- **GET /api/fashion/search** - Search items with Firestore queries

### 4.4 Designer Controller (Firestore Queries)
- **GET /api/designers** - List designers with filtering (Firestore queries)
- **GET /api/designers/{id}** - Get designer profile from Firestore
- **GET /api/designers/{id}/items** - Get designer's items collection
- **GET /api/designers/nearby** - Geographic queries for nearby designers
- **POST /api/designers/{id}/follow** - Follow designer (update Firestore)

### 4.5 Recommendation Controller (AI + Firebase)
- **POST /api/recommendations/complete-look** - AI suggestions + Firestore data
- **GET /api/recommendations/trending** - Trending items from analytics
- **POST /api/recommendations/feedback** - Store feedback in Firestore
- **GET /api/recommendations/daily** - Daily personalized recommendations

### 4.6 Media Controller (Firebase Storage)
- **POST /api/media/upload** - Upload images to Firebase Storage
- **GET /api/media/{path}** - Get signed URLs for images
- **DELETE /api/media/{path}** - Delete media from Firebase Storage

---

## 🔄 Step 5: Service Layer Implementation with Firebase

### 5.1 Firebase Authentication Service
- **Token verification** using Firebase Admin SDK
- **User session management** with Firebase tokens
- **Custom claims** for role-based access
- **Token refresh** and validation logic

### 5.2 Firestore Service (Core Data Operations)
- **Document CRUD operations** with type safety
- **Real-time listeners** for live data updates
- **Batch operations** for multiple document updates
- **Transaction support** for data consistency
- **Query optimization** for performance

### 5.3 User Service (Firebase Integration)
- **Profile management** with Firestore documents
- **Preference tracking** and real-time updates
- **Interaction logging** (likes, saves, views)
- **Privacy settings** and data export
- **User analytics** collection

### 5.4 Fashion Service (Real-time Catalog)
- **Item catalog management** with Firestore
- **Real-time inventory** status updates
- **Search and filtering** with compound queries
- **Personalized feed generation** using cached data
- **Like/save functionality** with real-time sync

### 5.5 Designer Service (Portfolio Management)
- **Designer profile management** in Firestore
- **Portfolio and collection** organization
- **Verification workflow** tracking
- **Contact facilitation** and messaging
- **Performance analytics** for designers

### 5.6 Firebase Storage Service
- **Image upload** and optimization
- **Signed URL generation** for secure access
- **Media organization** by collections
- **Automatic image resizing** using Cloud Functions
- **CDN integration** for global delivery

### 5.7 Recommendation Service (AI + Firebase)
- **Integration with Python AI agents**
- **Recommendation caching** in Firestore
- **User feedback collection** and analysis
- **Performance tracking** and optimization
- **Real-time recommendation** updates

### 5.8 Analytics Service (Firebase Analytics)
- **User behavior tracking** with custom events
- **Performance monitoring** and optimization
- **Business intelligence** data collection
- **A/B testing** framework integration
- **Real-time dashboards** for insights

### 5.9 Cache Management Service
- **Local cache** for frequently accessed data
- **Cache invalidation** strategies
- **Firestore data synchronization**
- **Performance optimization** techniques

---

## 🤖 Step 6: AI Agent Integration

### 6.1 Agent Client Interface
- Define common interface for all agent communications
- Request/response standardization
- Timeout and retry mechanisms
- Error handling strategies

### 6.2 Style Matcher Client
- Send user preferences to Python AI
- Receive style matching results
- Transform data for frontend consumption
- Cache frequently used results

### 6.3 Discovery Client
- Location-based designer discovery
- Filter and ranking logic
- Real-time availability checking
- Geographic optimization

### 6.4 Recommendation Client
- Complete-the-look suggestions
- Trend analysis requests
- Cross-designer recommendations
- Personalization parameters

### 6.5 Communication Patterns
- HTTP client configuration (WebClient)
- Request/response mapping
- Asynchronous processing
- Circuit breaker pattern for resilience

---

## 🛡️ Step 7: Security Implementation with Firebase

### 7.1 Firebase Authentication Flow
- **Firebase ID token** verification
- **Custom claims** for user roles and permissions
- **Token refresh** mechanism
- **Secure session management**
- **Multi-factor authentication** support

### 7.2 Authorization Strategy
- **Role-based access control** using Firebase custom claims
- **Resource-level permissions** based on Firestore security rules
- **API endpoint protection** with Firebase token validation
- **Rate limiting** per user and endpoint

### 7.3 Firebase Security Rules
```javascript
// Example Firestore security rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Function to check if user is authenticated
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Function to check user ownership
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users can only access their own data
    match /users/{userId} {
      allow read, write: if isAuthenticated() && isOwner(userId);
    }
    
    // Public read access to fashion items
    match /fashionItems/{itemId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && 
                     request.auth.uid == resource.data.designerId;
    }
    
    // Designer data access
    match /designers/{designerId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && isOwner(designerId);
    }
  }
}
```

### 7.4 Data Protection Measures
- **Input validation** and sanitization
- **Firebase security rules** for data access control
- **Encrypted sensitive data** in Firestore
- **Audit logging** for data access
- **GDPR compliance** with data export/deletion

### 7.5 API Security
- **Firebase token validation** middleware
- **CORS configuration** for allowed origins
- **Request rate limiting** per user
- **Input sanitization** and validation
- **Error message security** (no sensitive data exposure)

---

## ✅ Step 8: Testing Strategy

### 8.1 Unit Testing
- Service layer testing
- Repository testing
- Controller testing with MockMvc
- Agent client testing with WireMock

### 8.2 Integration Testing
- Database integration tests
- API endpoint testing
- Security testing
- AI agent integration testing

### 8.3 Performance Testing
- Load testing for APIs
- Database performance
- Agent communication latency
- Memory usage optimization

---

## 📦 Step 9: Deployment & DevOps

### 9.1 Environment Configuration
- Development environment setup
- Staging environment configuration
- Production environment preparation
- Environment-specific properties

### 9.2 Database Migration
- Flyway or Liquibase setup
- Migration scripts
- Data seeding for development
- Backup and recovery procedures

### 9.3 Monitoring & Logging
- Application logging configuration
- Health check endpoints
- Metrics collection (Micrometer)
- Error tracking and alerting

---

## 🔄 Step 10: Integration with Frontend

### 10.1 API Documentation
- OpenAPI/Swagger documentation
- Request/response examples
- Error code documentation
- Authentication flow documentation

### 10.2 CORS Configuration
- Frontend domain allowlisting
- Headers and methods configuration
- Credentials handling
- Security considerations

### 10.3 Data Transfer Objects
- Consistent JSON structure
- Field validation
- Null handling
- Pagination support

---

## 📈 Step 11: Optimization & Scaling

### 11.1 Performance Optimization
- Database query optimization
- Caching strategies (Redis)
- Connection pooling
- Lazy loading for relationships

### 11.2 Scalability Preparation
- Stateless design
- Load balancer compatibility
- Database partitioning considerations
- Microservice boundaries

### 11.3 Monitoring & Analytics
- User behavior tracking
- API usage metrics
- Performance monitoring
- Business intelligence data collection

---

## 🎯 MVP Implementation Priority with Firebase

### Phase 1 (Weeks 1-2): Firebase Infrastructure Setup
1. **Firebase project creation** and service configuration
2. **Spring Boot Firebase integration** and authentication
3. **Firestore database design** and security rules
4. **Basic user authentication** with Firebase Auth
5. **Core entity models** for Firebase documents

### Phase 2 (Weeks 3-4): Core Features with Firestore
1. **User management** with Firestore real-time sync
2. **Fashion item catalog** with Firebase Storage integration
3. **Designer profiles** and portfolio management
4. **Basic recommendation engine** with cached results
5. **Real-time data synchronization** setup

### Phase 3 (Weeks 5-6): AI Integration & Advanced Features
1. **AI agent client implementation** with Firebase data
2. **Recommendation service** with Firestore caching
3. **Personalized feed generation** using real-time data
4. **Firebase Analytics** integration for user tracking
5. **Performance optimization** and caching strategies

### Phase 4 (Weeks 7-8): Production Ready & Deploy
1. **Security hardening** with Firebase security rules
2. **Performance optimization** and monitoring setup
3. **Firebase hosting** and production deployment
4. **Documentation completion** and API testing
5. **Firebase monitoring** and analytics dashboard

---

## 📋 Development Checklist

### Setup Phase
- [ ] Initialize Spring Boot project
- [ ] Configure development environment
- [ ] Set up database
- [ ] Configure security basics

### Core Development
- [ ] Implement entity models
- [ ] Create repository layer
- [ ] Build service layer
- [ ] Develop API controllers
- [ ] Integrate with AI agents

### Quality Assurance
- [ ] Write unit tests
- [ ] Implement integration tests
- [ ] Security testing
- [ ] Performance testing

### Deployment Ready
- [ ] Environment configuration
- [ ] Database migration scripts
- [ ] API documentation
- [ ] Monitoring setup

This guide provides a comprehensive roadmap for developing your Spring backend while maintaining alignment with the multi-agent architecture and ensuring scalability for future enhancements.