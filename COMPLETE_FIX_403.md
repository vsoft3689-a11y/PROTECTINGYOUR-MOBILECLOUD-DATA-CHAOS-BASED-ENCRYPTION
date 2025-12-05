# Complete Fix for 403 Forbidden Error

## The Problem

You're getting **403 Forbidden** on all admin endpoints because:
1. Your user role in database is not `ADMIN`, OR
2. You haven't logged in again after changing your role

## Complete Solution (Follow EVERY Step)

### Step 1: Check Current Role in Database

Open MySQL command line and run:

```sql
USE encryption_db;
SELECT username, role FROM users;
```

**Note down your username** from the list.

### Step 2: Update Your Role to ADMIN

Run this SQL command (replace `YOUR_USERNAME` with your actual username):

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'YOUR_USERNAME';
```

**Example:** If your username is `john`, run:
```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'john';
```

### Step 3: Verify Role Was Updated

```sql
SELECT username, role FROM users WHERE username = 'YOUR_USERNAME';
```

**Must show:** `role = 'ADMIN'`

### Step 4: Clear Browser Storage

1. Open browser console (Press **F12**)
2. Go to **Console** tab
3. Run this command:
   ```javascript
   localStorage.clear(); sessionStorage.clear(); console.log('Cleared!');
   ```
4. Close ALL browser windows completely

### Step 5: Restart Browser

- **Completely close** your browser
- **Reopen** the browser
- Go to `http://localhost:3000`

### Step 6: Login Again

1. Click "Login"
2. Enter your username and password
3. Click "Login"

**IMPORTANT:** This creates a NEW JWT token with your ADMIN role!

### Step 7: Test Admin Access

After logging in, try accessing the admin panel. It should work now.

---

## If Using Default Admin Account

If you want to use the default admin account created on startup:

### Step 1: Check if Admin Exists

```sql
USE encryption_db;
SELECT username, role FROM users WHERE username = 'admin';
```

### Step 2: Set Role to ADMIN

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
```

### Step 3: Verify

```sql
SELECT username, role FROM users WHERE username = 'admin';
```

Should show: `role = 'ADMIN'`

### Step 4: Clear Storage and Login

1. Run in browser console: `localStorage.clear()`
2. Close browser completely
3. Reopen and login with:
   - Username: `admin`
   - Password: `admin123`

---

## Quick Diagnostic Test

After logging in, open browser console (F12) and run:

```javascript
// Check your token
const token = localStorage.getItem('token');
if (token) {
  const payload = JSON.parse(atob(token.split('.')[1]));
  console.log('Username:', payload.sub);
  console.log('Roles in token:', payload.roles);
  console.log('Has ADMIN role?', payload.roles && payload.roles.includes('ADMIN'));
}
```

**Expected output:**
- `Roles in token: ROLE_ADMIN` ✅
- `Has ADMIN role? true` ✅

If you see `ROLE_USER` instead, you need to:
1. Check database role again
2. Clear storage
3. Login again

---

## Common Mistakes

❌ **Mistake 1:** Updating role but not logging in again
- Fix: You MUST logout and login again!

❌ **Mistake 2:** Just refreshing the page
- Fix: You MUST clear storage and close browser completely

❌ **Mistake 3:** Wrong username in SQL
- Fix: Check your exact username from: `SELECT username FROM users;`

---

## Copy-Paste Quick Fix

Run these SQL commands (replace `YOUR_USERNAME`):

```sql
USE encryption_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'YOUR_USERNAME';
SELECT username, role FROM users WHERE username = 'YOUR_USERNAME';
```

Then:
1. Browser console: `localStorage.clear()`
2. Close browser completely
3. Reopen and login

---

## Still Not Working?

### Check Backend Logs

Look at your backend console for errors. Restart backend:

```bash
cd backend
mvn spring-boot:run
```

### Check Database Connection

Make sure backend can connect to MySQL. Check `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/encryption_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Test with Test Endpoint

After logging in, test this endpoint in browser console:

```javascript
fetch('http://localhost:8080/api/test/user-info', {
  headers: {
    'Authorization': 'Bearer ' + localStorage.getItem('token')
  }
})
.then(r => r.json())
.then(data => {
  console.log('User Info:', data);
  console.log('Is Admin?', data.isAdmin);
});
```

This will show your current role from the backend.

---

## Summary

1. ✅ Update role in database: `UPDATE users SET role = 'ADMIN' WHERE username = 'YOUR_USERNAME';`
2. ✅ Verify: `SELECT username, role FROM users WHERE username = 'YOUR_USERNAME';`
3. ✅ Clear storage: `localStorage.clear()` in browser console
4. ✅ Close browser completely
5. ✅ Reopen and login again
6. ✅ Test admin panel

**Follow ALL steps - don't skip any!**

