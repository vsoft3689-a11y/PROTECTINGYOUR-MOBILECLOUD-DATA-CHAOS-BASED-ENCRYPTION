# Quick Fix: 403 Forbidden Error

## The Problem
You're getting **403 Forbidden** because your user doesn't have the ADMIN role, or you haven't logged in again after changing your role.

## Quick Fix (Choose One)

### Option 1: Make Yourself Admin (If You're Already Registered)

1. **Connect to MySQL:**
   ```bash
   mysql -u root -p
   ```

2. **Run this SQL:**
   ```sql
   USE encryption_db;
   UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
   ```

3. **Replace `'your_username'` with your actual username!**

4. **Logout and Login Again** - This is CRITICAL!

### Option 2: Use the Default Admin User

If the auto-created admin exists:

1. **Login with default credentials:**
   - Username: `admin`
   - Password: `admin123`

2. **If that doesn't work, verify in MySQL:**
   ```sql
   USE encryption_db;
   SELECT username, role FROM users WHERE username = 'admin';
   ```

3. **If role is not ADMIN:**
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
   ```

4. **Logout and login again**

### Option 3: Create a New Admin User

1. **Register a new user** through the frontend
2. **Make them admin in MySQL:**
   ```sql
   USE encryption_db;
   UPDATE users SET role = 'ADMIN' WHERE username = 'new_username';
   ```
3. **Logout and login** with the new admin user

## After Making Changes

**IMPORTANT: You MUST logout and login again!**

The JWT token is created at login time and contains your role. If you change your role in the database:
- ✅ Database has new role
- ❌ Your JWT token still has old role
- ✅ Solution: Logout → Login again → New token with correct role

## Verify It Worked

1. **Check database:**
   ```sql
   SELECT username, role FROM users WHERE username = 'your_username';
   ```
   Should show: `role = 'ADMIN'`

2. **Logout and login again** in the application

3. **Try accessing admin panel** - should work now!

## Still Not Working?

1. Clear browser storage:
   - Press F12 (Developer Tools)
   - Console tab → Type: `localStorage.clear()`
   - Close browser completely
   - Reopen and login again

2. Check backend is running and restart it:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

3. Check browser console (F12) for any other errors

