# Check Your Admin Role - Diagnostic Steps

## Step 1: Check Database Role

Run this in MySQL:

```sql
USE encryption_db;

-- Check all users and their roles
SELECT id, username, email, role FROM users;

-- Check specific user
SELECT username, role FROM users WHERE username = 'your_username';
```

**Expected Result:** `role = 'ADMIN'`

If it shows `USER`, you need to update it:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

## Step 2: Check Your JWT Token

Open browser console (F12) and run this:

```javascript
// Get your token
const token = localStorage.getItem('token');

if (!token) {
  console.error('No token found! You need to login first.');
} else {
  // Decode the token (without verification)
  const payload = JSON.parse(atob(token.split('.')[1]));
  console.log('Token payload:', payload);
  console.log('Roles in token:', payload.roles);
  console.log('Username:', payload.sub);
}
```

**Expected Result:**
- `roles: "ROLE_ADMIN"` or `roles: "ROLE_USER,ROLE_ADMIN"`
- If you see `"ROLE_USER"` only, your token doesn't have admin role

## Step 3: Check User Info in Frontend

Run this in browser console:

```javascript
// Check what user info is stored
const user = JSON.parse(localStorage.getItem('user') || '{}');
console.log('Stored user info:', user);
console.log('Role:', user.role);
```

## Step 4: Fix Steps

1. **If database role is not ADMIN:**
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
   ```

2. **Clear browser storage:**
   ```javascript
   localStorage.clear();
   sessionStorage.clear();
   ```

3. **Close browser completely and reopen**

4. **Login again** - this will create a new JWT token with ADMIN role

5. **Verify new token has ADMIN role:**
   ```javascript
   const token = localStorage.getItem('token');
   const payload = JSON.parse(atob(token.split('.')[1]));
   console.log('New token roles:', payload.roles);
   ```

## Quick Fix Commands

Run these in MySQL:

```sql
USE encryption_db;

-- Show all users
SELECT username, role FROM users;

-- Make yourself admin (replace with your username)
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';

-- Verify
SELECT username, role FROM users WHERE username = 'your_username';
```

Then:
1. **Logout** from the application
2. **Clear browser storage** (or close browser)
3. **Login again**
4. Check admin panel

