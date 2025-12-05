# Fix Based on Your Database

## What I See in Your Database

- ✅ `admin` user has role: `ADMIN`
- ❌ `bhagath singh` user has role: `USER`

## Solution

### Option 1: Make "bhagath singh" Admin (Recommended)

In SQLyog, run this query in the query editor:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'bhagath singh';
```

Then:
1. Right-click the `users` table → Refresh
2. Verify the role changed to `ADMIN`
3. In browser console (F12), run: `localStorage.clear()`
4. Close browser completely
5. Reopen and login again as "bhagath singh"

### Option 2: Login as Admin User

1. In browser console (F12), run: `localStorage.clear()`
2. Close browser completely
3. Reopen and login with:
   - Username: `admin`
   - Password: `admin123`

## Quick Copy-Paste for SQLyog

1. Click on "Query 1" tab
2. Clear any existing query
3. Paste this:

```sql
USE encryption_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'bhagath singh';
SELECT username, role FROM users WHERE username = 'bhagath singh';
```

4. Click "Execute" button (or press F9)
5. Check the results - should show `role = 'ADMIN'`

Then clear browser storage and login again!

