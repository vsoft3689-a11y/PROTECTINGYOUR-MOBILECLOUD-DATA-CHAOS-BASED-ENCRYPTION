# Fix 403 Forbidden Error - Admin Access

## Problem

You're getting **403 Forbidden** when trying to access admin endpoints. This means you're authenticated but don't have ADMIN role.

## Solution Steps

### Step 1: Verify Your Role in Database

Check your current role:

```sql
USE encryption_db;
SELECT id, username, email, role FROM users WHERE username = 'your_username';
```

**Expected:** `role = 'ADMIN'`

### Step 2: Set Your Role to ADMIN

If your role is `USER`, update it:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

Or for the default admin user:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
```

### Step 3: Verify Role is Set

```sql
SELECT username, role FROM users WHERE username = 'your_username';
```

Should show: `role = 'ADMIN'`

### Step 4: Logout and Login Again

**IMPORTANT:** You MUST logout and login again for the new role to take effect!

1. Click "Logout" in the application
2. Login again with your credentials
3. The new JWT token will contain your ADMIN role

### Step 5: Test Admin Access

After logging in again, try accessing the admin panel. It should work now.

## Why This Happens

The JWT token contains your role at the time of login. When you update your role in the database:
- The database has the new role ✅
- But your JWT token still has the old role ❌
- Solution: Login again to get a new token with the correct role ✅

## Quick Fix Script

Run this in MySQL to make yourself admin:

```sql
USE encryption_db;

-- Update your username to admin
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';

-- Verify
SELECT username, role FROM users WHERE role = 'ADMIN';
```

Then logout and login again in the application.

## For Default Admin User

If you're using the default admin created on startup:

```sql
USE encryption_db;

-- Check if admin exists
SELECT username, role FROM users WHERE username = 'admin';

-- If role is not ADMIN, update it
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
```

## Still Getting 403?

1. **Double-check role in database:**
   ```sql
   SELECT username, role FROM users WHERE username = 'your_username';
   ```

2. **Clear browser storage and login again:**
   - Open browser console (F12)
   - Run: `localStorage.clear()`
   - Close and reopen browser
   - Login again

3. **Check backend logs** for authentication errors

4. **Verify JWT token contains ADMIN role:**
   - Open browser console (F12)
   - Run: `JSON.parse(atob(localStorage.getItem('token').split('.')[1]))`
   - Look for "roles" field - should contain "ROLE_ADMIN"

## Test Your Access

After fixing, test with curl:

```bash
# Get your token from browser localStorage first
TOKEN="your_jwt_token_here"

# Test admin endpoint
curl -X GET http://localhost:8080/api/admin/statistics \
  -H "Authorization: Bearer $TOKEN"
```

Should return 200 OK with statistics, not 403 Forbidden.

