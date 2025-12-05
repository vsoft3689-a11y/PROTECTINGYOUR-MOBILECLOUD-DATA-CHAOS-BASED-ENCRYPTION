# Software Requirements Specification (SRS)
## Protecting Your Mobile Cloud Data Using Chaos-Based Encryption

**Document Version:** 1.0  
**Date:** December 2024  
**Project:** Cloud Encryption System with Searchable Encryption  
**System:** Mobile Cloud Data Protection System

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) document describes the functional and non-functional requirements for a secure cloud storage system that uses chaos-based encryption combined with fuzzy keyword searchable encryption. The system enables users to store encrypted documents in the cloud and perform fuzzy keyword searches without exposing their data or search queries.

### 1.2 Scope
The system provides:
- Secure document storage using chaos-based encryption
- Fuzzy keyword searchable encryption using Locality Sensitive Hashing (LSH)
- User authentication and authorization
- Document access control with request/approval mechanism
- Cloud storage integration (Dropbox)
- Admin dashboard for system monitoring

### 1.3 Definitions, Acronyms, and Abbreviations
- **SRS**: Software Requirements Specification
- **LSH**: Locality Sensitive Hashing
- **JWT**: JSON Web Token
- **AES**: Advanced Encryption Standard
- **API**: Application Programming Interface
- **REST**: Representational State Transfer
- **UI**: User Interface
- **RBAC**: Role-Based Access Control

### 1.4 References
- IEEE 830-1998 Standard for Software Requirements Specifications
- Spring Boot Documentation
- React Documentation
- Dropbox API Documentation

### 1.5 Overview
This document is organized into sections describing:
- Overall description of the system
- Functional requirements
- Non-functional requirements
- System architecture
- Database design
- Security requirements

---

## 2. Overall Description

### 2.1 Product Perspective
The Cloud Encryption System is a web-based application consisting of:
- **Backend**: Spring Boot REST API server
- **Frontend**: React.js web application
- **Database**: MySQL relational database
- **Cloud Storage**: Dropbox integration (with local fallback)

### 2.2 Product Functions
1. **User Management**
   - User registration and authentication
   - Role-based access control (USER/ADMIN)
   - Failed login attempt tracking

2. **Document Management**
   - Upload documents with manual keywords
   - Automatic keyword extraction
   - Document encryption using chaos-based encryption
   - Secure document download and decryption
   - Document deletion

3. **Fuzzy Keyword Search**
   - Search documents using keywords
   - Handle typos and keyword variations using LSH
   - Ranked search results by relevance
   - Search across all documents (with access control)

4. **Access Control**
   - Request access to other users' documents
   - Approve/reject access requests
   - Track access request status

5. **Cloud Storage**
   - Store encrypted files in Dropbox
   - Local storage fallback
   - Automatic file synchronization

6. **Administration**
   - View system statistics
   - Monitor users and documents
   - Track top searched keywords
   - View search performance metrics

### 2.3 User Classes and Characteristics

#### 2.3.1 Regular Users
- Can register and login
- Upload, search, and download documents
- Request access to other users' documents
- Manage own documents

#### 2.3.2 Administrators
- All regular user privileges
- Access admin dashboard
- View system statistics
- Monitor all users and documents

### 2.4 Operating Environment
- **Backend**: Java 17+, Spring Boot 3.2.0, MySQL 8+
- **Frontend**: Modern web browsers (Chrome, Firefox, Edge, Safari)
- **Server**: Windows/Linux/macOS
- **Network**: HTTP/HTTPS protocol

### 2.5 Design and Implementation Constraints
- Must use chaos-based encryption algorithm
- Must support fuzzy keyword search
- Must integrate with Dropbox cloud storage
- Must use MySQL database
- Must follow RESTful API design principles

### 2.6 Assumptions and Dependencies
- Users have stable internet connection
- MySQL database server is available
- Dropbox account and API credentials are configured
- Users understand basic file upload/download operations

---

## 3. System Features

### 3.1 User Authentication and Authorization

#### 3.1.1 User Registration
- **Description**: New users can create accounts
- **Priority**: High
- **Input**: Username, password, email
- **Processing**: 
  - Validate input fields
  - Hash password using BCrypt
  - Create user account with USER role
  - Generate JWT token
- **Output**: User account created, authentication token returned

#### 3.1.2 User Login
- **Description**: Existing users can login to the system
- **Priority**: High
- **Input**: Username, password
- **Processing**:
  - Validate credentials
  - Check failed login attempts (optional lockout)
  - Generate JWT token
  - Update last login timestamp
- **Output**: Authentication token, user information

#### 3.1.3 Role-Based Access Control
- **Description**: System enforces different permissions based on user roles
- **Priority**: High
- **Roles**: USER, ADMIN
- **USER Permissions**: 
  - Upload/download own documents
  - Search documents
  - Request access to others' documents
- **ADMIN Permissions**:
  - All USER permissions
  - Access admin dashboard
  - View system statistics

### 3.2 Document Upload and Encryption

#### 3.2.1 Document Upload
- **Description**: Users can upload documents with optional manual keywords
- **Priority**: High
- **Input**: 
  - File (multipart file)
  - Optional: Manual keywords (comma-separated)
- **Processing**:
  1. Generate chaos-based encryption key using:
     - Username
     - Current timestamp
     - Logistic map algorithm
  2. Encrypt file using AES with chaos-generated key
  3. Extract keywords:
     - Use manual keywords (highest priority)
     - Extract from file content (if text file)
     - Extract from filename
  4. Index keywords using LSH hashing
  5. Store encrypted file:
     - Upload to Dropbox (if enabled)
     - Fallback to local storage if Dropbox fails
  6. Save document metadata to database
- **Output**: Document uploaded, encrypted, and indexed

#### 3.2.2 Chaos-Based Encryption
- **Description**: Uses chaotic mathematical functions for key generation
- **Priority**: High
- **Algorithm**: Logistic Map
  - Formula: x_n+1 = r * x_n * (1 - x_n)
  - Parameter r = 3.999 (chaotic behavior)
  - Dynamic key generation based on user and timestamp
- **Encryption**: AES-256 with chaos-generated keys
- **Key Storage**: Stored securely in database per document

### 3.3 Fuzzy Keyword Search

#### 3.3.1 Keyword-Based Search
- **Description**: Users can search documents using keywords
- **Priority**: High
- **Input**: Search query (keywords)
- **Processing**:
  1. Extract keywords from search query
  2. Generate LSH hashes for fuzzy matching
  3. Search ALL documents (not just user's own)
  4. Match keywords using:
     - Manual keywords (exact match, highest priority)
     - Auto-extracted keywords (LSH fuzzy matching)
     - Filename keywords (lowest priority)
  5. Rank documents by relevance score
  6. Log search query (hashed for privacy)
- **Output**: Ranked list of matching documents

#### 3.3.2 Locality Sensitive Hashing (LSH)
- **Description**: Enables fuzzy matching for typos and variations
- **Priority**: High
- **Method**: MinHash with shingle-based approach
  - Shingle size: 3 characters (n-grams)
  - Number of hash functions: 5
  - Band size: 2
- **Features**:
  - Handles typos and spelling variations
  - Supports partial keyword matches
  - Privacy-preserving (hashes keywords)

#### 3.3.3 Ranking Algorithm
- **Description**: Documents are ranked by relevance to search query
- **Priority**: Medium
- **Factors**:
  - Keyword frequency in document
  - Match ratio (how many keywords matched)
  - Document size normalization
  - Manual keywords weighted higher
- **Output**: Documents sorted by relevance score

### 3.4 Document Download and Decryption

#### 3.4.1 Document Download
- **Description**: Users can download documents (own or with approved access)
- **Priority**: High
- **Processing**:
  1. Check user permissions:
     - Is document owner? → Allow download
     - Has approved access request? → Allow download
     - Otherwise → Auto-create access request
  2. Retrieve encrypted file from storage (Dropbox or local)
  3. Decrypt file using chaos key
  4. Return decrypted file to user
- **Output**: Decrypted document file

#### 3.4.2 Access Control
- **Description**: Non-owners must request access before downloading
- **Priority**: High
- **Workflow**:
  1. User (requester) attempts to download document
  2. System checks if user is owner
  3. If not owner:
     - Check if access request exists
     - If not, auto-create access request
     - Show message: "Access request sent to owner"
  4. Owner receives pending request
  5. Owner can approve or reject
  6. Requester sees status update
  7. Approved users can download

### 3.5 Access Request Management

#### 3.5.1 Request Access
- **Description**: Users can request access to other users' documents
- **Priority**: High
- **Input**: Document ID, optional message
- **Processing**:
  - Create access request with PENDING status
  - Link to document and requester
  - Store request timestamp
- **Output**: Access request created

#### 3.5.2 Approve/Reject Requests
- **Description**: Document owners can approve or reject access requests
- **Priority**: High
- **Input**: Request ID, action (approve/reject)
- **Processing**:
  - Verify owner is authorized
  - Update request status
  - Store response timestamp
- **Output**: Request status updated

#### 3.5.3 View Requests
- **Description**: Users can view their pending requests and request history
- **Priority**: Medium
- **Features**:
  - Owners see pending requests for their documents
  - Requesters see their own request status
  - Shows document name, requester/owner, status, timestamp

### 3.6 Cloud Storage Integration

#### 3.6.1 Dropbox Integration
- **Description**: Store encrypted files in Dropbox cloud storage
- **Priority**: Medium
- **Features**:
  - Automatic upload to Dropbox
  - Organized folder structure: `/cloud-encryption/users/{userId}/`
  - Local storage fallback if Dropbox unavailable
  - Configurable via application properties

#### 3.6.2 Local Storage Fallback
- **Description**: Store files locally if cloud storage fails
- **Priority**: Medium
- **Features**:
  - Automatic fallback mechanism
  - Error logging
  - Seamless user experience

### 3.7 Admin Dashboard

#### 3.7.1 System Statistics
- **Description**: View overall system statistics
- **Priority**: Medium
- **Metrics**:
  - Total number of users
  - Total number of documents
  - Total storage used
  - Average response time

#### 3.7.2 User Management
- **Description**: View and monitor all users
- **Priority**: Medium
- **Information**:
  - User list with details
  - Failed login attempts
  - Registration dates

#### 3.7.3 Document Management
- **Description**: View all documents in the system
- **Priority**: Medium
- **Information**:
  - Document list across all users
  - File sizes
  - Upload dates

#### 3.7.4 Top Keywords
- **Description**: View most searched keywords
- **Priority**: Low
- **Features**:
  - Ranking by search count
  - Configurable limit (default: 10)

---

## 4. External Interface Requirements

### 4.1 User Interfaces

#### 4.1.1 Login Page
- Username input field
- Password input field
- Login button
- Link to registration page

#### 4.1.2 Registration Page
- Username input field
- Email input field
- Password input field
- Register button

#### 4.1.3 User Dashboard
- Navigation bar with logout
- Document upload section
- Fuzzy keyword search box
- Document list table with:
  - File name
  - Keywords (badges)
  - File size
  - Upload date
  - Actions (Download/Delete)
- Pending Access Requests section (for owners)
- My Access Requests section (for requesters)

#### 4.1.4 Admin Dashboard
- Navigation bar
- Statistics cards
- Tabs for:
  - Statistics
  - Users
  - Documents
  - Top Keywords

### 4.2 Hardware Interfaces
- Standard web server hardware
- Database server
- Network connectivity

### 4.3 Software Interfaces

#### 4.3.1 Backend API
- RESTful API endpoints
- JSON data format
- JWT authentication headers

#### 4.3.2 Database
- MySQL 8+ database
- JDBC connection
- JPA/Hibernate ORM

#### 4.3.3 Cloud Storage
- Dropbox API v2
- OAuth 2.0 authentication
- File upload/download endpoints

### 4.4 Communication Interfaces
- HTTP/HTTPS protocol
- REST API endpoints
- JSON request/response format
- CORS support for cross-origin requests

---

## 5. System Features (Detailed)

### 5.1 Keyword Management

#### 5.1.1 Manual Keywords
- **Description**: Users can add keywords when uploading documents
- **Input**: Comma-separated keywords
- **Priority**: High
- **Usage**: Helps improve search accuracy

#### 5.1.2 Automatic Keyword Extraction
- **Description**: System extracts keywords from file content and filename
- **Methods**:
  - Text files: Extract from content
  - All files: Extract from filename
- **Priority**: High

### 5.2 Search Features

#### 5.2.1 Search Scope
- **Description**: Search across ALL documents (with access control)
- **Priority**: High
- **Implementation**: 
  - Shows documents from all users
  - Displays owner information
  - Different download options based on ownership

#### 5.2.2 Search Privacy
- **Description**: Search queries are hashed for privacy
- **Priority**: High
- **Implementation**: Only hash stored, not actual query text

---

## 6. Non-Functional Requirements

### 6.1 Performance Requirements
- Search response time: < 2 seconds for typical queries
- File upload: Support files up to 50MB
- Concurrent users: Support at least 100 concurrent users
- Database queries: Optimized with indexes

### 6.2 Security Requirements
- **Encryption**: All documents encrypted using AES-256
- **Key Management**: Chaos-based key generation, unique per document
- **Authentication**: JWT-based, token expiration
- **Password Storage**: BCrypt hashing with salt
- **Access Control**: Role-based access control
- **Privacy**: Search queries and keywords hashed

### 6.3 Reliability Requirements
- System uptime: 99% availability
- Data backup: Regular database backups
- Error handling: Graceful error handling with user-friendly messages
- Fallback mechanism: Local storage if cloud storage fails

### 6.4 Usability Requirements
- Intuitive user interface
- Responsive design (works on desktop and mobile)
- Clear error messages
- Loading indicators for long operations

### 6.5 Scalability Requirements
- Support increasing number of users
- Support increasing number of documents
- Database indexing for performance
- Cloud storage for file scalability

### 6.6 Portability Requirements
- Cross-platform compatibility
- Standard web technologies
- No platform-specific dependencies

---

## 7. Database Design

### 7.1 Database Schema

#### 7.1.1 Users Table
```sql
- id: BIGINT (Primary Key)
- username: VARCHAR(50) UNIQUE
- password: VARCHAR(255)
- email: VARCHAR(100)
- role: ENUM('USER', 'ADMIN')
- failed_login_attempts: INT
- last_login_attempt: DATETIME
- created_at: TIMESTAMP
- updated_at: TIMESTAMP
```

#### 7.1.2 Documents Table
```sql
- id: BIGINT (Primary Key)
- file_name: VARCHAR(255)
- file_path: VARCHAR(500)
- encrypted_file_path: VARCHAR(500)
- file_size: BIGINT
- mime_type: VARCHAR(100)
- manual_keywords: TEXT
- chaos_key: TEXT
- user_id: BIGINT (Foreign Key -> users.id)
- uploaded_at: TIMESTAMP
- updated_at: TIMESTAMP
```

#### 7.1.3 Keywords Table
```sql
- id: BIGINT (Primary Key)
- word: VARCHAR(255)
- lsh_hash: VARCHAR(255)
- search_count: INT
- created_at: TIMESTAMP
- updated_at: TIMESTAMP
```

#### 7.1.4 Document_Keywords Table
```sql
- id: BIGINT (Primary Key)
- document_id: BIGINT (Foreign Key -> documents.id)
- keyword_id: BIGINT (Foreign Key -> keywords.id)
- frequency: INT
- relevance_score: DOUBLE
```

#### 7.1.5 Search_Logs Table
```sql
- id: BIGINT (Primary Key)
- user_id: BIGINT (Foreign Key -> users.id)
- document_id: BIGINT (Foreign Key -> documents.id)
- search_query_hash: VARCHAR(255)
- response_time: BIGINT
- searched_at: TIMESTAMP
```

#### 7.1.6 Ranking_Index Table
```sql
- id: BIGINT (Primary Key)
- document_id: BIGINT (Foreign Key -> documents.id)
- keyword_hash: VARCHAR(255)
- rank_score: DOUBLE
```

#### 7.1.7 Access_Requests Table
```sql
- id: BIGINT (Primary Key)
- document_id: BIGINT (Foreign Key -> documents.id)
- requester_id: BIGINT (Foreign Key -> users.id)
- owner_id: BIGINT (Foreign Key -> users.id)
- status: ENUM('PENDING', 'APPROVED', 'REJECTED')
- message: TEXT
- requested_at: TIMESTAMP
- responded_at: TIMESTAMP
```

---

## 8. System Architecture

### 8.1 Architecture Overview
- **Presentation Layer**: React.js frontend
- **Application Layer**: Spring Boot REST API
- **Business Logic Layer**: Service classes
- **Data Access Layer**: JPA Repositories
- **Data Layer**: MySQL Database
- **Storage Layer**: Dropbox Cloud Storage / Local File System

### 8.2 Technology Stack

#### Backend
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- MySQL 8+
- JWT (JSON Web Tokens)
- Dropbox Core SDK
- BCrypt for password hashing

#### Frontend
- React 18
- React Router DOM
- Bootstrap 5
- Axios
- Context API

#### Database
- MySQL 8+
- JPA/Hibernate ORM

### 8.3 Component Diagram
```
┌─────────────┐
│   React UI  │
└──────┬──────┘
       │ HTTP/REST
┌──────▼──────────────────┐
│  Spring Boot Backend    │
│  ┌──────────────────┐   │
│  │ REST Controllers │   │
│  └────────┬─────────┘   │
│  ┌────────▼─────────┐   │
│  │  Service Layer   │   │
│  └────────┬─────────┘   │
│  ┌────────▼─────────┐   │
│  │  Repository      │   │
│  └────────┬─────────┘   │
└───────────┼─────────────┘
            │
    ┌───────┴────────┐
    │                │
┌───▼────┐    ┌─────▼──────┐
│ MySQL  │    │  Dropbox   │
│Database│    │   Cloud    │
└────────┘    └────────────┘
```

---

## 9. Security Requirements

### 9.1 Authentication and Authorization
- JWT token-based authentication
- Token expiration (24 hours default)
- Role-based access control (RBAC)
- Password hashing with BCrypt

### 9.2 Data Encryption
- All documents encrypted using AES-256
- Chaos-based key generation (unique per document)
- Keys stored securely in database
- Encrypted files stored in cloud

### 9.3 Privacy Protection
- Search queries hashed before storage
- Keywords hashed using LSH
- No plaintext search queries in logs

### 9.4 Access Control
- Users can only access own documents by default
- Access requests required for others' documents
- Owners must approve access requests
- Admin access to all system data

---

## 10. API Specifications

### 10.1 Authentication Endpoints
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login

### 10.2 Document Endpoints
- `GET /api/documents` - Get user's documents
- `POST /api/documents/upload` - Upload document (with keywords)
- `GET /api/documents/all` - Get all documents (for browsing)
- `GET /api/documents/{id}` - Download document
- `DELETE /api/documents/{id}` - Delete document

### 10.3 Search Endpoints
- `POST /api/search` - Fuzzy keyword search

### 10.4 Access Request Endpoints
- `POST /api/access-requests/request` - Request access to document
- `POST /api/access-requests/{id}/approve` - Approve request
- `POST /api/access-requests/{id}/reject` - Reject request
- `GET /api/access-requests/pending` - Get pending requests (for owners)
- `GET /api/access-requests/my-requests` - Get my requests (for requesters)

### 10.5 Admin Endpoints
- `GET /api/admin/users` - Get all users
- `GET /api/admin/documents` - Get all documents
- `GET /api/admin/keywords/top?limit=10` - Get top keywords
- `GET /api/admin/statistics` - Get system statistics

---

## 11. Algorithms and Methods

### 11.1 Chaos-Based Encryption Algorithm

#### 11.1.1 Key Generation
1. Combine username and timestamp
2. Generate SHA-256 hash
3. Use first byte as seed (0-255, normalized to 0-1)
4. Apply logistic map: x_n+1 = r * x_n * (1 - x_n)
   - Parameter r = 3.999 (chaotic region)
   - Iterate 100 times for each byte
5. Generate 256-bit key (32 bytes)
6. Base64 encode key

#### 11.1.2 Encryption Process
1. Generate chaos key
2. Convert key to AES SecretKeySpec
3. Encrypt file using AES/ECB/PKCS5Padding
4. Store encrypted file and key separately

### 11.2 Locality Sensitive Hashing (LSH)

#### 11.2.1 Shingle Generation
- Extract n-grams (3-character shingles)
- Convert to lowercase
- Create set of unique shingles

#### 11.2.2 MinHash Generation
- Generate multiple hash functions (5)
- For each hash function, find minimum hash value
- Store MinHash values

#### 11.2.3 Band Hashing
- Group MinHashes into bands (size 2)
- Hash each band separately
- Generate multiple LSH hashes for fuzzy matching

### 11.3 Ranking Algorithm
1. Calculate keyword frequency score
2. Calculate match ratio (keywords matched / keywords searched)
3. Normalize by document size
4. Combine scores: `keywordScore * matchRatio * sizeFactor`
5. Sort documents by relevance score

---

## 12. User Stories

### 12.1 As a User
1. I want to register and login so I can access the system
2. I want to upload documents with keywords so I can organize my files
3. I want to search documents using keywords so I can find files quickly
4. I want to download my documents so I can access them
5. I want to request access to others' documents so I can view shared files
6. I want to see my access request status so I know if I can download

### 12.2 As a Document Owner
1. I want to see pending access requests so I can approve/reject them
2. I want to approve access requests so others can download my documents
3. I want to reject access requests to protect my documents

### 12.3 As an Administrator
1. I want to view system statistics so I can monitor the system
2. I want to see all users so I can manage accounts
3. I want to see all documents so I can monitor storage
4. I want to see top keywords so I can understand usage patterns

---

## 13. Future Enhancements

1. Neural-based key generation for enhanced security
2. Multimedia encryption support (images, videos)
3. Multi-layer encryption using chaos theory
4. Integration with multiple cloud providers (AWS S3, Azure Blob)
5. Real-time collaboration features
6. Mobile application (iOS/Android)
7. Document version control
8. Advanced search filters
9. Email notifications for access requests
10. Two-factor authentication (2FA)

---

## 14. Appendices

### 14.1 Glossary
- **Chaos Theory**: Mathematical study of dynamical systems with sensitive dependence on initial conditions
- **Logistic Map**: A polynomial mapping used to model population growth, exhibits chaotic behavior
- **Locality Sensitive Hashing**: Technique for approximate nearest neighbor search
- **MinHash**: Technique for quickly estimating similarity between sets
- **Shingle**: N-gram (sequence of n consecutive characters/words)

### 14.2 Abbreviations
- AES: Advanced Encryption Standard
- API: Application Programming Interface
- JWT: JSON Web Token
- LSH: Locality Sensitive Hashing
- RBAC: Role-Based Access Control
- REST: Representational State Transfer
- SRS: Software Requirements Specification

---

**Document Prepared By:** Development Team  
**Date:** December 2024  
**Version:** 1.0  
**Status:** Approved

---

*This SRS document describes all implemented features and requirements of the Cloud Encryption System project.*

