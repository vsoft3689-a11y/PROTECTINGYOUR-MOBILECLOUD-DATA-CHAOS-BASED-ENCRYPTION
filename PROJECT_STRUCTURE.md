# Project Structure

This document provides an overview of the complete project structure for the Cloud Encryption System.

## Backend (Spring Boot)

### Configuration Files
- `backend/pom.xml` - Maven dependencies and build configuration
- `backend/src/main/resources/application.properties` - Application configuration (database, JWT, file upload)

### Main Application
- `backend/src/main/java/com/encryption/CloudEncryptionApplication.java` - Spring Boot main class

### Entities (Database Models)
- `backend/src/main/java/com/encryption/entity/User.java` - User entity with authentication
- `backend/src/main/java/com/encryption/entity/Document.java` - Document entity
- `backend/src/main/java/com/encryption/entity/Keyword.java` - Keyword entity with LSH hash
- `backend/src/main/java/com/encryption/entity/DocumentKeyword.java` - Document-Keyword relationship
- `backend/src/main/java/com/encryption/entity/SearchLog.java` - Search log entity
- `backend/src/main/java/com/encryption/entity/RankingIndex.java` - Ranking index entity

### Repositories (Data Access)
- `backend/src/main/java/com/encryption/repository/UserRepository.java`
- `backend/src/main/java/com/encryption/repository/DocumentRepository.java`
- `backend/src/main/java/com/encryption/repository/KeywordRepository.java`
- `backend/src/main/java/com/encryption/repository/DocumentKeywordRepository.java`
- `backend/src/main/java/com/encryption/repository/SearchLogRepository.java`
- `backend/src/main/java/com/encryption/repository/RankingIndexRepository.java`

### Services (Business Logic)
- `backend/src/main/java/com/encryption/service/ChaosEncryptionService.java` - Chaos-based encryption/decryption
- `backend/src/main/java/com/encryption/service/LSHService.java` - Locality Sensitive Hashing for fuzzy search
- `backend/src/main/java/com/encryption/service/RankingService.java` - Document ranking algorithm
- `backend/src/main/java/com/encryption/service/UserService.java` - User management
- `backend/src/main/java/com/encryption/service/DocumentService.java` - Document upload/download/management
- `backend/src/main/java/com/encryption/service/SearchService.java` - Fuzzy keyword search
- `backend/src/main/java/com/encryption/service/AdminService.java` - Admin dashboard services

### Security Components
- `backend/src/main/java/com/encryption/config/SecurityConfig.java` - Spring Security configuration
- `backend/src/main/java/com/encryption/security/JwtTokenProvider.java` - JWT token generation/validation
- `backend/src/main/java/com/encryption/security/JwtAuthenticationFilter.java` - JWT authentication filter
- `backend/src/main/java/com/encryption/security/CustomUserDetailsService.java` - User details service

### Controllers (REST APIs)
- `backend/src/main/java/com/encryption/controller/AuthController.java` - Authentication endpoints
- `backend/src/main/java/com/encryption/controller/DocumentController.java` - Document management endpoints
- `backend/src/main/java/com/encryption/controller/SearchController.java` - Search endpoints
- `backend/src/main/java/com/encryption/controller/AdminController.java` - Admin endpoints

### DTOs (Data Transfer Objects)
- `backend/src/main/java/com/encryption/dto/RegisterRequest.java`
- `backend/src/main/java/com/encryption/dto/LoginRequest.java`
- `backend/src/main/java/com/encryption/dto/AuthResponse.java`
- `backend/src/main/java/com/encryption/dto/DocumentDTO.java`
- `backend/src/main/java/com/encryption/dto/SearchRequest.java`
- `backend/src/main/java/com/encryption/dto/UserDTO.java`

## Frontend (React)

### Configuration
- `frontend/package.json` - npm dependencies and scripts
- `frontend/public/index.html` - HTML template

### Core Files
- `frontend/src/index.js` - React entry point
- `frontend/src/index.css` - Global styles
- `frontend/src/App.js` - Main app component with routing

### Context
- `frontend/src/context/AuthContext.js` - Authentication context provider

### Services
- `frontend/src/services/api.js` - Axios API client with interceptors

### Components
- `frontend/src/components/Login.js` - Login page
- `frontend/src/components/Register.js` - Registration page
- `frontend/src/components/Dashboard.js` - User dashboard with document management and search
- `frontend/src/components/AdminDashboard.js` - Admin dashboard with statistics and monitoring

## Documentation
- `README.md` - Complete setup and usage instructions
- `PROJECT_STRUCTURE.md` - This file
- `.gitignore` - Git ignore rules

## Key Features Implementation

### Chaos-Based Encryption
- **Location**: `ChaosEncryptionService.java`
- Uses logistic map (x_n+1 = r * x_n * (1 - x_n)) for unpredictable key generation
- Dynamic key generation based on username and timestamp
- AES encryption with chaos-generated keys

### Fuzzy Keyword Search
- **Location**: `LSHService.java`
- Uses Locality Sensitive Hashing (LSH) with MinHash
- Shingle-based (n-gram) approach for similarity matching
- Handles typos and keyword variations

### Ranking Algorithm
- **Location**: `RankingService.java`
- Combines keyword frequency, match ratio, and document size
- Normalized relevance scores
- Supports fuzzy matching with similarity thresholds

### Security Features
- JWT-based authentication
- Password hashing with BCrypt
- Failed login attempt tracking
- Keyword and search query hashing for privacy
- Role-based access control (USER/ADMIN)

## Database Tables

1. **users** - User accounts and authentication
2. **documents** - Encrypted document metadata
3. **keywords** - Extracted keywords with LSH hashes
4. **document_keywords** - Keyword-document relationships
5. **search_logs** - Search query logs (hashed)
6. **ranking_index** - Document ranking scores

All tables are automatically created by Hibernate on first run (spring.jpa.hibernate.ddl-auto=update).

## API Endpoints Summary

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login

### Documents
- `GET /api/documents` - Get user's documents
- `POST /api/documents/upload` - Upload document
- `GET /api/documents/{id}` - Download document
- `DELETE /api/documents/{id}` - Delete document

### Search
- `POST /api/search` - Fuzzy keyword search

### Admin (requires ADMIN role)
- `GET /api/admin/users` - Get all users
- `GET /api/admin/documents` - Get all documents
- `GET /api/admin/keywords/top?limit=10` - Get top keywords
- `GET /api/admin/statistics` - Get system statistics

## Testing the System

1. Start MySQL database
2. Update database credentials in `application.properties`
3. Start backend: `cd backend && mvn spring-boot:run`
4. Start frontend: `cd frontend && npm start`
5. Open browser to `http://localhost:3000`
6. Register a new user
7. Upload documents and test search functionality

For admin access:
- After registration, update user role in database:
  ```sql
  UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
  ```

## File Upload Location

Encrypted files are stored in the `./uploads` directory (configurable in `application.properties`).

## Notes

- All files are encrypted before storage
- Search operations use hashed queries for privacy
- Keywords are indexed with LSH hashes for fuzzy matching
- Documents are ranked by relevance during search
- System handles text file keyword extraction automatically
