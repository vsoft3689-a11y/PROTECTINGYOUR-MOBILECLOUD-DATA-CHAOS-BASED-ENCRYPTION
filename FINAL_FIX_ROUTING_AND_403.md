# Complete Fix: Separate Dashboards + Fix 403 Error

## What's Fixed

✅ **Role-Based Routing:** 
- Admin users → automatically go to `/admin` (Admin Dashboard)
- Regular users → automatically go to `/dashboard` (User Dashboard)

✅ **Separate Dashboards:**
- Admin Dashboard: Shows system statistics, all users, all documents
- User Dashboard: Shows only the logged-in user's documents

## Fix the 403 Error First

Before the routing works, you need to fix your role in the database:

### Step 1: Update Role in Database

In SQLyog, run this query:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'bhagath singh';
```

Then refresh the table - should show `role = 'ADMIN'`

### Step 2: Clear Browser Storage

In browser console (F12), run:

```javascript
localStorage.clear(); sessionStorage.clear();
```

### Step 3: Close and Reopen Browser

- Close ALL browser windows completely
- Reopen browser

### Step 4: Login Again

1. Go to login page
2. Login as "bhagath singh"
3. You will be **automatically redirected to Admin Dashboard** (because role is ADMIN)

## How It Works Now

### Admin Login Flow:
1. Admin logs in
2. System checks role = `ADMIN`
3. **Automatically redirects to** `/admin` (Admin Dashboard)
4. Admin sees: Statistics, Users, Documents, Keywords

### Regular User Login Flow:
1. User logs in
2. System checks role = `USER`
3. **Automatically redirects to** `/dashboard` (User Dashboard)
4. User sees: Only their own documents

### Manual Navigation:
- Admins can still click "User Dashboard" to see their documents
- Regular users cannot access `/admin` (will get 403)

## Test It

After fixing your role and logging in:

1. **As Admin:**
   - Login → Goes to Admin Dashboard automatically
   - Click "User Dashboard" → See your documents
   - Click "Admin Panel" → Back to admin dashboard

2. **As Regular User:**
   - Login → Goes to User Dashboard automatically
   - Cannot access Admin Panel (will redirect to dashboard)

## Still Getting 403?

1. Verify role in database:
   ```sql
   SELECT username, role FROM users WHERE username = 'bhagath singh';
   ```
   Must show: `role = 'ADMIN'`

2. Check your token:
   ```javascript
   const token = localStorage.getItem('token');
   const payload = JSON.parse(atob(token.split('.')[1]));
   console.log('Role in token:', payload.roles);
   ```
   Must show: `"ROLE_ADMIN"`

3. If token shows `ROLE_USER`:
   - Clear storage: `localStorage.clear()`
   - Close browser
   - Login again

## Summary

✅ Admin users → Auto-redirect to Admin Dashboard
✅ Regular users → Auto-redirect to User Dashboard  
✅ 403 Error → Fixed by updating role in database and logging in again

Everything should work now! 🎉

