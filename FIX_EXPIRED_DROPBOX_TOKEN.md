# 🔑 Fix: Expired Dropbox Access Token

## 🚨 Error You're Seeing

```
Download failed: expired_access_token
```

**This means:** Your Dropbox access token has expired!

---

## ✅ Quick Fix

### **Step 1: Regenerate Dropbox Access Token**

1. **Go to Dropbox Developer Console:**
   ```
   https://www.dropbox.com/developers/apps
   ```

2. **Click on your app**
   - Find your app in the list
   - Click on it

3. **Go to "Settings" tab**
   - Click "Settings" in the left menu

4. **Scroll to "OAuth 2" section**
   - Find "Generated access token"
   - Or "OAuth 2" section

5. **Generate New Token:**
   - Click **"Generate"** or **"Regenerate"** button
   - **IMPORTANT:** Copy the new token immediately!

---

### **Step 2: Update Configuration**

1. **Open:** `backend/src/main/resources/application.properties`

2. **Find line 27:**
   ```properties
   dropbox.access-token=sl.u.AGLr63tvdQ2V7MVQ5byvzXLjMjnfTI3AWIURkZUC3pT2hOUhDgMSYw2efLmijS6Drp8ePOxDTUjslkeVLInpBLfas6_Gh6BetsFoC-hq
   ```

3. **Replace with your new token:**
   ```properties
   dropbox.access-token=YOUR_NEW_TOKEN_HERE
   ```

4. **Save the file!**

---

### **Step 3: Restart Backend Server** ⭐ CRITICAL

**You MUST restart the server for changes to take effect!**

```bash
# Stop the server (Ctrl+C)
cd backend
mvn spring-boot:run
```

---

### **Step 4: Test**

1. **Try downloading a file again**
2. **Should work now!**

---

## 📋 Summary

**The Problem:**
- Dropbox access token expired

**The Fix:**
1. ✅ Regenerate token at Dropbox Developer Console
2. ✅ Update `application.properties`
3. ✅ Restart backend server
4. ✅ Test download

---

## 💡 Why Tokens Expire

Dropbox access tokens can expire for security reasons:
- Security best practice
- Prevents unauthorized access
- Need to regenerate periodically

---

**After regenerating the token and restarting, downloads should work!** 🔑

