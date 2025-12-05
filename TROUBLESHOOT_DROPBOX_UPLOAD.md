# 🔧 Troubleshooting Dropbox Upload Error

## Current Error

You're seeing: **"Upload failed: Failed to upload to Dropbox: Failed to upload file to Dropbox:"**

This error message is nested and doesn't show the actual problem. Let me help you diagnose it.

---

## 🔍 Common Causes

### 1. **Invalid or Expired Access Token**

The most common issue is an invalid Dropbox access token.

**To Fix:**
1. Go to: https://www.dropbox.com/developers/apps
2. Click on your app
3. Go to **"Permissions"** tab
4. Make sure these scopes are enabled:
   - `files.content.write` ✅
   - `files.content.read` ✅
   - `files.metadata.write` ✅
5. Go to **"Settings"** tab
6. Click **"Generate access token"**
7. Copy the new token
8. Update `backend/src/main/resources/application.properties`:
   ```properties
   dropbox.access-token=YOUR_NEW_TOKEN_HERE
   ```
9. Restart your backend server

---

### 2. **Dropbox SDK Not Loaded**

The Dropbox SDK might not be in your classpath.

**To Fix:**
```bash
cd backend
mvn clean install -DskipTests
```

Then restart your server.

---

### 3. **Network/Firewall Issues**

Your server might not be able to reach Dropbox API.

**To Check:**
- Make sure your internet connection is working
- Check if firewall is blocking outbound connections

---

### 4. **Path Format Issues**

The file path might be incorrectly formatted.

**Check the backend logs** - they should now show the exact error.

---

## 🔍 How to Get More Information

### Check Backend Server Logs

Look at your backend server console output. The error should now show:

1. **Full stack trace** (printed to console)
2. **Root cause message** (shown to user)

### Common Dropbox API Errors:

- **`invalid_access_token`** - Token is invalid/expired
- **`path/conflict/folder`** - Folder already exists (this is OK, can be ignored)
- **`path/conflict/file`** - File already exists
- **`insufficient_permissions`** - Token doesn't have required permissions
- **`network_error`** - Network connection issue

---

## ✅ Quick Fix Steps

1. **Check Access Token:**
   ```bash
   # Open application.properties
   # Make sure dropbox.access-token has a valid token
   ```

2. **Regenerate Token:**
   - Go to Dropbox Developer Console
   - Generate new token
   - Update application.properties
   - Restart server

3. **Check Server Logs:**
   - Look at backend console output
   - Find the actual error message
   - Share it for more help

4. **Test Dropbox Connection:**
   Try uploading a small file and check the error message

---

## 📝 Next Steps

After making changes:

1. **Restart Backend Server**
2. **Try uploading again**
3. **Check the new error message** - it should be more specific now
4. **Share the error** if you need more help

The improved error handling will now show you the **actual Dropbox error** instead of the generic message!

