-- ============================================
-- CHECK AND FIX ADMIN ROLE - RUN IN MySQL
-- ============================================

USE encryption_db;

-- Step 1: Check all users and their roles
SELECT '=== CURRENT USERS AND ROLES ===' AS '';
SELECT id, username, email, role, created_at FROM users ORDER BY id;

-- Step 2: Find users with USER role (need to change to ADMIN)
SELECT '=== USERS THAT NEED ADMIN ROLE ===' AS '';
SELECT username, role FROM users WHERE role = 'USER' OR role IS NULL;

-- Step 3: Show current admin users
SELECT '=== CURRENT ADMIN USERS ===' AS '';
SELECT username, role FROM users WHERE role = 'ADMIN';

-- ============================================
-- TO FIX: Uncomment and run ONE of these:
-- ============================================

-- Option 1: Make a specific user admin (replace 'username_here' with actual username)
-- UPDATE users SET role = 'ADMIN' WHERE username = 'username_here';

-- Option 2: Make the default admin user admin
-- UPDATE users SET role = 'ADMIN' WHERE username = 'admin';

-- Option 3: Make ALL users admin (for testing only!)
-- UPDATE users SET role = 'ADMIN';

-- ============================================
-- VERIFY THE CHANGE:
-- ============================================
-- Run this after updating:
-- SELECT username, role FROM users WHERE username = 'your_username';

