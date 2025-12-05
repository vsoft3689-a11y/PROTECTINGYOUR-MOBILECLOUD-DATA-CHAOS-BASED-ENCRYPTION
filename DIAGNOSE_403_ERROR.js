// Run this in Browser Console (F12) to diagnose the 403 error

console.log("=== ADMIN ROLE DIAGNOSTIC ===");

// 1. Check if you're logged in
const token = localStorage.getItem('token');
const user = JSON.parse(localStorage.getItem('user') || '{}');

console.log("\n1. LOGIN STATUS:");
if (!token) {
  console.error("❌ NOT LOGGED IN - You need to login first!");
} else {
  console.log("✅ You are logged in");
  
  // 2. Decode JWT token
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    console.log("\n2. JWT TOKEN DETAILS:");
    console.log("   Username:", payload.sub);
    console.log("   Roles in token:", payload.roles);
    
    const hasAdminRole = payload.roles && payload.roles.includes('ADMIN');
    if (hasAdminRole) {
      console.log("   ✅ Token has ADMIN role");
    } else {
      console.error("   ❌ Token does NOT have ADMIN role");
      console.error("   Current roles:", payload.roles);
    }
  } catch (e) {
    console.error("❌ Error decoding token:", e);
  }
}

console.log("\n3. STORED USER INFO:");
console.log("   User:", user);
console.log("   Role:", user.role || 'NOT SET');

if (user.role === 'ADMIN') {
  console.log("   ✅ User info shows ADMIN role");
} else {
  console.error("   ❌ User info does NOT show ADMIN role");
}

console.log("\n4. SOLUTION:");
console.log("   If your token doesn't have ADMIN role:");
console.log("   1. Update your role in database to ADMIN");
console.log("   2. Run: localStorage.clear()");
console.log("   3. Close browser and reopen");
console.log("   4. Login again");

console.log("\n=== END DIAGNOSTIC ===");

