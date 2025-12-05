# Cloud Encryption System - Chaos-Based Encryption with Searchable Encryption

A secure cloud storage system that uses chaos-based encryption combined with fuzzy keyword searchable encryption. This system enables users to store encrypted documents in the cloud and perform fuzzy keyword searches without exposing their data or search queries.

## Features

- **Chaos-Based Encryption**: Uses chaotic mathematical functions (logistic map) to generate unpredictable encryption keys
- **Fuzzy Keyword Search**: Find documents even with typos or keyword variations using Locality Sensitive Hashing (LSH)
- **Ranked Search Results**: Results are sorted by relevance score
- **User Authentication**: Secure JWT-based authentication with optional biometric verification
- **Document Management**: Upload, download, and delete encrypted documents
- **Admin Dashboard**: Monitor users, documents, search statistics, and top keywords
- **Privacy Protection**: Search queries and keywords are hashed to protect user privacy

## Technology Stack

### Backend
- **Spring Boot 3.2.0**: REST API framework
- **Spring Security**: Authentication and authorization
- **JPA/Hibernate**: Database ORM
- **MySQL 8+**: Relational database
- **JWT**: Token-based authentication
- **AES Encryption**: Chaotic key-based encryption

### Frontend
- **React 18**: User interface framework
- **React Router**: Client-side routing
- **Bootstrap 5**: UI styling
- **Axios**: HTTP client

## Project Structure

```
encryption/
├── backend/                 # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/encryption/
│   │   │   │   ├── config/         # Configuration classes
│   │   │   │   ├── controller/     # REST controllers
│   │   │   │   ├── dto/            # Data transfer objects
│   │   │   │   ├── entity/         # JPA entities
│   │   │   │   ├── repository/     # Data repositories
│   │   │   │   ├── security/       # Security components
│   │   │   │   └── service/        # Business logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── frontend/               # React frontend
│   ├── public/
│   ├── src/
│   │   ├── components/     # React components
│   │   ├── context/        # React context (Auth)
│   │   ├── services/       # API services
│   │   └── App.js
│   └── package.json
└── README.md
```

## Prerequisites

- **Java 17** or higher
- **Node.js 16+** and npm
- **MySQL 8+** database server
- **Maven 3.6+** (for backend)

## Setup Instructions

### 1. Database Setup

1. Install MySQL 8+ if not already installed
2. Create a new database:
   ```sql
   CREATE DATABASE encryption_db;
   ```
3. Update database credentials in `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

### 2. Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Build the project using Maven:
   ```bash
   mvn clean install
   ```

3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```

   Or run the main class directly:
   ```bash
   java -jar target/cloud-encryption-1.0.0.jar
   ```

   The backend will start on `http://localhost:8080`

4. Create the first admin user (optional - you can modify the database directly):
   - Register a user through the API
   - Update the user role to ADMIN in the database:
     ```sql
     UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
     ```

### 3. Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm start
   ```

   The frontend will start on `http://localhost:3000`

## Configuration

### Backend Configuration (`application.properties`)

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/encryption_db
spring.datasource.username=root
spring.datasource.password=your_password

# JWT
jwt.secret=your_secret_key_here_minimum_256_bits
jwt.expiration=86400000

# File Upload
file.upload-dir=./uploads
spring.servlet.multipart.max-file-size=50MB
```

### Frontend Configuration

The frontend API base URL is configured in `frontend/src/services/api.js`. Make sure it matches your backend URL.

## Usage

### User Registration

1. Open the application in your browser (`http://localhost:3000`)
2. Click "Register" and fill in:
   - Username
   - Email
   - Password
   - Optional: Fingerprint hash for biometric verification

### User Login

1. Enter your username and password
2. Optionally provide fingerprint hash for additional security
3. Click "Login"

### Document Management

1. **Upload Document**:
   - Click "Upload Document" button
   - Select a file (will be encrypted automatically)
   - File is encrypted using chaos-based encryption before upload

2. **Search Documents**:
   - Enter keywords in the search bar
   - System performs fuzzy matching (handles typos)
   - Results are ranked by relevance

3. **Download Document**:
   - Click "Download" next to any document
   - File is decrypted automatically

4. **Delete Document**:
   - Click "Delete" next to any document
   - Confirmation required

### Admin Dashboard

Admins can access:
- System statistics (total users, documents, searches)
- User list with failed login attempts
- All documents across all users
- Top searched keywords

## API Endpoints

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

### Admin (Requires ADMIN role)
- `GET /api/admin/users` - Get all users
- `GET /api/admin/documents` - Get all documents
- `GET /api/admin/keywords/top?limit=10` - Get top keywords
- `GET /api/admin/statistics` - Get system statistics

## Security Features

1. **Chaos-Based Encryption**: Uses logistic map for unpredictable key generation
2. **Password Hashing**: BCrypt password hashing
3. **JWT Authentication**: Secure token-based authentication
4. **Keyword Hashing**: Search queries and keywords are hashed to protect privacy
5. **LSH Fuzzy Matching**: Enables fuzzy search without revealing exact keywords
6. **Failed Login Tracking**: Monitors and logs failed login attempts

## Database Schema

- **users**: User accounts and authentication
- **documents**: Encrypted document metadata
- **keywords**: Extracted keywords with LSH hashes
- **document_keywords**: Keyword-document relationships with frequency
- **search_logs**: Search query logs (hashed)
- **ranking_index**: Document ranking scores

## Troubleshooting

### Backend Issues

1. **Port already in use**: Change `server.port` in `application.properties`
2. **Database connection failed**: Check MySQL credentials and ensure MySQL is running
3. **JWT errors**: Ensure JWT secret is at least 256 bits

### Frontend Issues

1. **API connection failed**: Check backend is running and CORS is configured
2. **Build errors**: Run `npm install` again and clear node_modules if needed

## Future Enhancements

- Neural-based key generation for enhanced security
- Multimedia encryption support
- Multi-layer encryption using chaos
- Integration with large-scale cloud providers (AWS S3, Azure Blob)
- Real-time collaboration features
- Mobile application support

## License

This project is for educational purposes.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Support

For issues or questions, please open an issue on the project repository.

## Authors

Developed as part of the Cloud Encryption System project based on the Software Requirements Specification.
