# Troubleshooting: "Failed to load statistics" Error

## Common Causes and Solutions

### 1. **Authentication/Authorization Issue**

**Problem:** Admin role not properly set in JWT token

**Solution:**
- Check if you're logged in as admin
- Verify role in database:
  ```sql
  SELECT username, role FROM users WHERE username = 'your_username';
  ```
- Should show `role = 'ADMIN'`
- **Logout and login again** to refresh JWT token

### 2. **Backend Not Running**

**Problem:** Backend server is not running on port 8080

**Solution:**
- Check if backend is running:
  ```bash
  cd backend
  mvn spring-boot:run
  ```
- Look for: `Started CloudEncryptionApplication`
- Check console for errors

### 3. **CORS Configuration**

**Problem:** Frontend can't access backend API

**Solution:**
- Check `backend/src/main/resources/application.properties`:
  ```properties
  cors.allowed-origins=http://localhost:3000
  ```
- Restart backend after changes
- Check browser console for CORS errors

### 4. **Database Connection Issue**

**Problem:** Backend can't connect to database

**Solution:**
- Verify MySQL is running
- Check database credentials in `application.properties`
- Test connection:
  ```sql
  mysql -u root -p
  USE encryption_db;
  ```
- Check backend logs for connection errors

### 5. **Empty Database (New Installation)**

**Problem:** Database tables don't exist yet

**Solution:**
- The tables are auto-created on first run
- Check if tables exist:
  ```sql
  SHOW TABLES;
  ```
- Should see: `users`, `documents`, `keywords`, `search_logs`, etc.
- If missing, restart backend to trigger table creation

### 6. **JWT Token Expired/Invalid**

**Problem:** Token is expired or invalid

**Solution:**
- Logout and login again
- Check token expiration in `application.properties`:
  ```properties
  jwt.expiration=86400000
  ```
- Clear browser localStorage if needed:
  ```javascript
  localStorage.clear();
  ```

## Debug Steps

### Step 1: Check Browser Console (F12)

1. Open browser developer tools (F12)
2. Go to "Console" tab
3. Look for red error messages
4. Check "Network" tab for failed requests

### Step 2: Check Backend Logs

Look at the backend console output for:
- Error messages
- Stack traces
- Database connection errors
- Authentication failures

### Step 3: Test API Endpoint Directly

Use curl or Postman to test:

```bash
# Get your JWT token from browser localStorage first
curl -X GET http://localhost:8080/api/admin/statistics \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

### Step 4: Verify Admin Access

Test if admin endpoints work:

```bash
# Should return 200 OK (not 403 Forbidden)
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## Quick Fixes

### Fix 1: Restart Backend
```bash
cd backend
mvn spring-boot:run
```

### Fix 2: Clear Frontend Cache
```bash
cd frontend
npm start
# Or clear browser cache: Ctrl+Shift+Delete
```

### Fix 3: Re-login as Admin
- Logout completely
- Login again with admin credentials
- Check "Admin Panel" link appears

### Fix 4: Check Database Tables
```sql
USE encryption_db;
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM documents;
SELECT COUNT(*) FROM keywords;
SELECT COUNT(*) FROM search_logs;
```

## Expected Behavior

When working correctly:
- ✅ Statistics tab loads immediately
- ✅ Shows counts (may be 0 for new installation)
- ✅ No error messages
- ✅ All tabs work (Users, Documents, Keywords)

## Error Message Meanings

| Error Message | Meaning | Solution |
|--------------|---------|----------|
| "Failed to load statistics" | Generic API error | Check browser console for details |
| "401 Unauthorized" | Not logged in / Invalid token | Login again |
| "403 Forbidden" | Not admin role | Verify role is ADMIN |
| "Network Error" | Backend not running | Start backend server |
| "CORS error" | Cross-origin issue | Check CORS config |
| "500 Internal Server Error" | Backend error | Check backend logs |

## Still Not Working?

1. **Check all error messages** in browser console (F12)
2. **Check backend logs** for exceptions
3. **Verify database connection**
4. **Test with curl/Postman** to isolate frontend vs backend issue
5. **Check network tab** in browser for HTTP status codes

## Contact Support

If issue persists, provide:
- Browser console errors
- Backend log errors
- Database connection status
- HTTP status code from Network tab

