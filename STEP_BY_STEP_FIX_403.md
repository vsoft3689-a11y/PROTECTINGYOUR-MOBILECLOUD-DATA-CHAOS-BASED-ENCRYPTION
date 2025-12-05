# Step-by-Step Fix for 403 Error

## Follow These Steps EXACTLY

### Step 1: Check Your Database Role

Open MySQL and run:

```sql
USE encryption_db;
SELECT username, role FROM users;
```

**Find your username** and check if `role = 'ADMIN'`

### Step 2: Update Your Role to ADMIN

If your role is `USER` or `NULL`, run this SQL:

```sql
-- Replace 'your_username' with YOUR actual username
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';

-- Verify it worked
SELECT username, role FROM users WHERE username = 'your_username';
```

**Should show:** `role = 'ADMIN'`

### Step 3: Clear Your Browser Storage

Open browser console (Press F12) and run:

```javascript
localStorage.clear();
sessionStorage.clear();
console.log("Storage cleared!");
```

### Step 4: Close Browser Completely

- Close ALL browser windows/tabs
- Don't just refresh - actually close the browser
- Reopen the browser

### Step 5: Login Again

1. Go to `http://localhost:3000/login`
2. Enter your username and password
3. Click Login

### Step 6: Verify You Have Admin Access

After logging in, you should see:
- "Admin Panel" link in the navigation menu
- Can access `/admin` route without 403 errors

---

## If You're Using Default Admin User

Default credentials:
- Username: `admin`
- Password: `admin123`

Make sure this user exists and has ADMIN role:

```sql
USE encryption_db;

-- Check if admin exists
SELECT username, role FROM users WHERE username = 'admin';

-- If role is not ADMIN, fix it
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';

-- Verify
SELECT username, role FROM users WHERE username = 'admin';
```

Then:
1. Clear browser storage
2. Close browser
3. Login with `admin` / `admin123`

---

## Quick Copy-Paste SQL Commands

### For Any User:

```sql
USE encryption_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'YOUR_USERNAME_HERE';
SELECT username, role FROM users WHERE username = 'YOUR_USERNAME_HERE';
```

### For Default Admin:

```sql
USE encryption_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
SELECT username, role FROM users WHERE username = 'admin';
```

---

## Why This Works

1. **Database update** = Sets your role to ADMIN ✅
2. **Clear storage** = Removes old JWT token ❌
3. **Close browser** = Ensures clean state ✅
4. **Login again** = Creates NEW JWT token with ADMIN role ✅

The JWT token is created at login time and contains your role. If you change your role in the database but don't login again, your old token still has the old role.

---

## Still Getting 403?

Run this in browser console after logging in to check your token:

```javascript
const token = localStorage.getItem('token');
if (token) {
  const payload = JSON.parse(atob(token.split('.')[1]));
  console.log('Your roles in token:', payload.roles);
  console.log('Should contain: ROLE_ADMIN');
}
```

If it doesn't show `ROLE_ADMIN`, then:
1. Your database role is still not ADMIN, OR
2. You didn't logout/login after changing the role

