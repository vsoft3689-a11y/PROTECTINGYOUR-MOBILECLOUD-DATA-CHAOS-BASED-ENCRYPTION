# Quick Start Guide

## Prerequisites Check

Before starting, ensure you have:
- ✅ Java 17 or higher installed (`java -version`)
- ✅ Maven 3.6+ installed (`mvn -version`)
- ✅ Node.js 16+ and npm installed (`node -v` and `npm -v`)
- ✅ MySQL 8+ running and accessible

## Step-by-Step Setup

### 1. Database Setup (5 minutes)

```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE encryption_db;

-- Exit MySQL
EXIT;
```

### 2. Backend Configuration (2 minutes)

1. Edit `backend/src/main/resources/application.properties`
2. Update these lines with your MySQL credentials:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

### 3. Start Backend (2 minutes)

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Wait for the message: `Started CloudEncryptionApplication`

### 4. Start Frontend (2 minutes)

Open a new terminal:

```bash
cd frontend
npm install
npm start
```

The browser should automatically open to `http://localhost:3000`

### 5. Create Your First Account

1. Click "Register"
2. Fill in:
   - Username: `admin`
   - Email: `admin@example.com`
   - Password: `admin123` (or your choice)
3. Click "Register"

### 6. Make Yourself Admin (Optional)

In MySQL:

```sql
USE encryption_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
```

Or wait - you can test as a regular user first!

## Testing the System

### As a Regular User:

1. **Upload a Document**:
   - Click "Upload Document"
   - Select a text file (`.txt`, `.md`, `.doc`, etc.)
   - File will be encrypted automatically

2. **Search Documents**:
   - Type keywords in the search box
   - Try fuzzy search: type "documen" to find "document"
   - Results are ranked by relevance

3. **Download Document**:
   - Click "Download" next to any document
   - File is decrypted automatically

### As an Admin:

1. Click "Admin Panel" in navigation
2. View:
   - System statistics
   - All users
   - All documents
   - Top searched keywords

## Troubleshooting

### Backend won't start:

- **Port 8080 in use**: Change `server.port=8081` in `application.properties`
- **Database connection failed**: 
  - Check MySQL is running: `mysql -u root -p`
  - Verify credentials in `application.properties`
  - Check database exists: `SHOW DATABASES;`

### Frontend won't start:

- **Port 3000 in use**: React will automatically try 3001
- **npm install fails**: Try `npm cache clean --force` then `npm install`

### Can't login:

- Check backend is running on port 8080
- Check browser console for errors
- Verify CORS is configured (should be automatic)

### Search not working:

- Make sure uploaded files are text files
- Check backend logs for errors
- Verify keywords were extracted (check database)

## Sample Test Files

Create test files to upload:

**test1.txt**:
```
This is a test document about cloud encryption.
It contains keywords like security, privacy, and data protection.
The system uses chaos-based encryption for maximum security.
```

**test2.txt**:
```
Another document discussing searchable encryption.
This system allows searching encrypted documents using fuzzy keywords.
Locality Sensitive Hashing enables approximate matching.
```

## API Testing with curl

### Register:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123","email":"test@test.com"}'
```

### Login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123"}'
```

Save the token from the response, then:

### Upload:
```bash
curl -X POST http://localhost:8080/api/documents/upload \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -F "file=@test1.txt"
```

## Next Steps

1. ✅ System is running!
2. ✅ Upload multiple documents
3. ✅ Test fuzzy search (try typos)
4. ✅ Check ranking (upload documents with different keyword frequencies)
5. ✅ Explore admin dashboard
6. ✅ Review the code to understand the architecture

## Support

- Check `README.md` for detailed documentation
- Review `PROJECT_STRUCTURE.md` for code organization
- Check backend logs: `backend/logs/application.log`
- Check browser console for frontend errors

Happy coding! 🚀
