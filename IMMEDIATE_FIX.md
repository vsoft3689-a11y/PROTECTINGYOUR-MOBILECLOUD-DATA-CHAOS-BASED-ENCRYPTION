# ⚡ IMMEDIATE FIX - Copy and Paste These Commands

## The Error You're Seeing

The **403 Forbidden** error means your account doesn't have ADMIN role in the JWT token.

## Fix in 3 Steps (Copy-Paste Ready)

### Step 1: Run These SQL Commands

Open MySQL command line and paste:

```sql
USE encryption_db;
SELECT username, role FROM users;
```

**Look at the output** - find YOUR username.

Then run (replace `your_actual_username`):

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_actual_username';
SELECT username, role FROM users WHERE username = 'your_actual_username';
```

**Must show:** `role = 'ADMIN'`

### Step 2: Clear Browser Storage

1. Press **F12** in your browser
2. Click **Console** tab
3. Paste this command and press Enter:

```javascript
localStorage.clear(); sessionStorage.clear(); location.reload();
```

### Step 3: Login Again

1. You'll be redirected to login page
2. Enter your username and password
3. Click Login

**Done!** Admin panel should work now.

---

## Alternative: Use Default Admin Account

If you want to use the pre-created admin account:

```sql
USE encryption_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
SELECT username, role FROM users WHERE username = 'admin';
```

Then:
1. Clear browser storage: `localStorage.clear()` in console
2. Login with:
   - Username: `admin`
   - Password: `admin123`

---

## Why This Happens

Your JWT token contains your role when you login. If you:
- Change role in database ✅
- But don't login again ❌
- Your token still has old role ❌

**Solution:** Login again = New token with correct role ✅

---

## Quick Test After Fix

Open browser console (F12) and run:

```javascript
const token = localStorage.getItem('token');
const payload = JSON.parse(atob(token.split('.')[1]));
console.log('Your role:', payload.roles);
```

Should show: `"ROLE_ADMIN"`

