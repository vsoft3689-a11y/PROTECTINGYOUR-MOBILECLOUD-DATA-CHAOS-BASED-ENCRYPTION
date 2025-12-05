# Admin Login Guide

## How Admin Login Works

**Admin uses the SAME login form as regular users!** The system automatically detects admin role and grants appropriate access.

### Login Steps:

1. **Go to Login Page:**
   - Open `http://localhost:3000/login`
   - Use your admin credentials

2. **Enter Credentials:**
   - Username: Your admin username
   - Password: Your admin password
   - (Optional) Fingerprint Hash: For biometric verification

3. **Click "Login"**

4. **System Behavior:**
   - If you're a regular user → Redirected to `/dashboard`
   - If you're an admin → Redirected to `/dashboard` with "Admin Panel" link visible
   - You can click "Admin Panel" to access admin features

## Creating Your First Admin

### ⭐ Method 1: Automatic Admin Creation (EASIEST - Recommended)

**The system now automatically creates a default admin user on first startup!**

1. **Start the backend application:**
   ```bash
   cd backend
   mvn spring-boot:run
   ```

2. **Check the console output** - You'll see:
   ```
   ========================================
   Default Admin User Created!
   Username: admin
   Password: admin123
   Email: admin@example.com
   ========================================
   ⚠️  IMPORTANT: Change the default password after first login!
   ========================================
   ```

3. **Login with default credentials:**
   - Username: `admin`
   - Password: `admin123`
   - Email: `admin@example.com`

4. **Customize default admin (Optional):**
   Edit `backend/src/main/resources/application.properties`:
   ```properties
   admin.auto-create=true
   admin.default.username=your_admin_username
   admin.default.password=your_secure_password
   admin.default.email=admin@yourdomain.com
   ```

### Method 2: Manual Database Update

1. **Register as a regular user:**
   - Go to registration page
   - Create account with any username
   - Complete registration

2. **Update role in MySQL database:**
   ```sql
   USE encryption_db;
   UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
   ```

3. **Logout and login again:**
   - The new role will be in the JWT token
   - You'll see "Admin Panel" in navigation

### Method 3: Direct Database Insert

```sql
USE encryption_db;

-- Insert admin directly (password is: admin123)
-- Note: Password must be BCrypt hashed
INSERT INTO users (username, password, email, role, failed_login_attempts, created_at, updated_at) 
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@example.com', 'ADMIN', 0, NOW(), NOW());
```

The BCrypt hash above corresponds to password: `admin123`

## Admin Features

Once logged in as admin, you can:

- ✅ Access `/admin` route (Admin Dashboard)
- ✅ View all users and their details
- ✅ View all documents across all users
- ✅ See top searched keywords
- ✅ View system statistics
- ✅ Monitor search performance

## Security Notes

- Admin endpoints are protected: `/api/admin/**` requires ADMIN role
- Frontend shows "Admin Panel" link only for admins
- Regular users cannot access admin routes (redirected to dashboard)
- All admin actions require valid JWT token with ADMIN role

## Testing Admin Login

1. Create admin user (use Method 1 or 2 above)
2. Login with admin credentials
3. Check browser console/network tab:
   - JWT token should contain role: "ADMIN"
   - API calls to `/api/admin/**` should succeed
4. You should see "Admin Panel" in navigation menu

