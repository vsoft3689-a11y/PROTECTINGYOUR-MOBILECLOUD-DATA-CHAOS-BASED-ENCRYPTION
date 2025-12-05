# How to Login as Admin - Complete Guide

## Quick Answer

**Admin uses the same login form as regular users!**

1. Go to: `http://localhost:3000/login`
2. Enter admin credentials
3. Click "Login"
4. You'll be redirected to dashboard
5. Click "Admin Panel" in the navigation menu

---

## Default Admin Credentials (Auto-Created)

When you start the backend for the first time, a default admin user is automatically created:

```
Username: admin
Password: admin123
Email: admin@example.com
```

**You'll see this in the console when the backend starts:**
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

---

## Step-by-Step Login Process

### 1. Start the Backend
```bash
cd backend
mvn spring-boot:run
```

**Look for the admin creation message in console!**

### 2. Start the Frontend
```bash
cd frontend
npm start
```

### 3. Open Browser
Navigate to: `http://localhost:3000`

### 4. Click "Login"
You'll see the login page

### 5. Enter Admin Credentials
- **Username:** `admin` (or your custom admin username)
- **Password:** `admin123` (or your custom password)
- **Fingerprint Hash:** (Optional - leave empty)

### 6. Click "Login" Button

### 7. Access Admin Features
After login, you'll see:
- Regular dashboard with your documents
- **"Admin Panel" link in the navigation bar** (only visible to admins)
- Click "Admin Panel" to access admin dashboard

---

## How Admin Access Works

### Authentication Flow:

1. **Login** → Admin uses same form as regular users
2. **JWT Token** → Contains user role (ADMIN or USER)
3. **Frontend Check** → Shows "Admin Panel" link only if role is ADMIN
4. **Backend Check** → Admin endpoints verify ADMIN role in JWT token

### What Happens After Login:

- **Regular User:**
  - Redirected to `/dashboard`
  - Can see only their documents
  - No "Admin Panel" link

- **Admin User:**
  - Redirected to `/dashboard`
  - Can see their documents
  - **"Admin Panel" link visible in navigation**
  - Can access `/admin` route

---

## Customizing Default Admin

Edit `backend/src/main/resources/application.properties`:

```properties
# Admin Configuration
admin.auto-create=true
admin.default.username=myadmin
admin.default.password=MySecurePassword123!
admin.default.email=myadmin@mydomain.com
```

Then restart the backend.

**To disable auto-creation:**
```properties
admin.auto-create=false
```

---

## Creating Additional Admins

### Method 1: Using Database (After First Admin Exists)

1. **Login as existing admin**
2. **Use admin dashboard to create users** (if feature exists)
   OR
3. **Manually update database:**
   ```sql
   USE encryption_db;
   UPDATE users SET role = 'ADMIN' WHERE username = 'new_admin_username';
   ```

### Method 2: Register Then Update Role

1. **Register as regular user** via frontend
2. **Login as existing admin**
3. **Update the user's role in database:**
   ```sql
   USE encryption_db;
   UPDATE users SET role = 'ADMIN' WHERE username = 'new_user';
   ```

---

## Admin Features

Once logged in as admin, you can:

✅ **View All Users**
- See all registered users
- View user details (email, failed login attempts, etc.)

✅ **View All Documents**
- See all documents from all users
- Monitor document uploads

✅ **View Statistics**
- Total users count
- Total documents count
- Total keywords indexed
- Total searches performed
- Average response time

✅ **View Top Keywords**
- See most searched keywords
- Monitor search trends

✅ **Access Admin API Endpoints**
- `/api/admin/users` - Get all users
- `/api/admin/documents` - Get all documents
- `/api/admin/keywords/top` - Get top keywords
- `/api/admin/statistics` - Get system statistics

---

## Security Notes

🔒 **Backend Protection:**
- Admin endpoints require `ADMIN` role
- Regular users cannot access `/api/admin/**`
- All requests need valid JWT token

🔒 **Frontend Protection:**
- Admin routes check role before rendering
- Regular users are redirected if trying to access `/admin`
- "Admin Panel" link only visible to admins

🔒 **Best Practices:**
- Change default admin password immediately
- Use strong passwords for admin accounts
- Limit number of admin users
- Regularly audit admin access logs

---

## Troubleshooting

### Can't see "Admin Panel" link?

1. **Check your role:**
   - Login and check browser console
   - JWT token should contain `"role": "ADMIN"`

2. **Verify in database:**
   ```sql
   SELECT username, role FROM users WHERE username = 'your_username';
   ```
   Should show `role = 'ADMIN'`

3. **Logout and login again:**
   - Role changes require new JWT token
   - Logout completely and login fresh

### "Access Denied" when accessing admin routes?

1. **Check JWT token** - Should have ADMIN role
2. **Check backend logs** - Look for authorization errors
3. **Verify role in database** - Make sure role is exactly `ADMIN` (not `admin` or `Admin`)

### Default admin not created?

1. **Check console output** - Look for error messages
2. **Check database connection** - Backend must connect to MySQL
3. **Check application.properties:**
   ```properties
   admin.auto-create=true
   ```
4. **Check if admin already exists:**
   ```sql
   SELECT * FROM users WHERE username = 'admin';
   ```

---

## Quick Reference

| What | How |
|------|-----|
| **Login URL** | `http://localhost:3000/login` |
| **Default Username** | `admin` |
| **Default Password** | `admin123` |
| **Admin Dashboard** | Click "Admin Panel" after login |
| **Change Password** | Update in database or via admin panel (if implemented) |
| **Create More Admins** | Update role in database to `ADMIN` |

---

## Summary

✅ **Admin login is the same as regular user login**
✅ **Default admin is auto-created on first startup**
✅ **Default credentials:** `admin` / `admin123`
✅ **Look for "Admin Panel" link after login**
✅ **All admin features accessible via admin dashboard**

**That's it! Admin login is simple and straightforward.** 🎉

