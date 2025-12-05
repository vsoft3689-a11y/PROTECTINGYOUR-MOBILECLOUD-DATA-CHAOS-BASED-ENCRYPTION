# 📦 Dropbox Cloud Storage Integration Setup Guide

## Overview
Your Cloud Encryption System now supports storing encrypted files in Dropbox cloud storage instead of local file system.

---

## 🔧 Setup Instructions

### Step 1: Create a Dropbox App

1. **Go to Dropbox App Console:**
   - Visit: https://www.dropbox.com/developers/apps
   - Sign in with your Dropbox account

2. **Create a New App:**
   - Click **"Create app"** button
   - Choose:
     - **API:** Scoped access
     - **Type of access:** Full Dropbox
     - **App name:** Cloud Encryption System (or any name)
   - Click **"Create app"**

3. **Configure App Permissions:**
   - In the app settings, ensure:
     - **Files and folders** permissions are enabled
     - **Full Dropbox** access is selected

### Step 2: Generate Access Token

1. **In your Dropbox App Dashboard:**
   - Scroll down to **"OAuth 2"** section
   - Under **"Generated access token"**, click **"Generate"**
   - Copy the generated access token (you'll need this)

   **⚠️ Important:** Keep this token secret! Don't share it or commit it to version control.

### Step 3: Configure Application

1. **Open `backend/src/main/resources/application.properties`**

2. **Update Dropbox Configuration:**
   ```properties
   # Dropbox Configuration
   dropbox.enabled=true
   dropbox.access-token=YOUR_DROPBOX_ACCESS_TOKEN_HERE
   dropbox.base-path=/cloud-encryption
   ```

3. **Replace `YOUR_DROPBOX_ACCESS_TOKEN_HERE`** with your actual access token from Step 2.

### Step 4: Restart Backend Server

1. Stop your backend server
2. Start it again:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

---

## ✅ Verification

### Test Upload:
1. Login to your application
2. Upload a document
3. Check your Dropbox account at `/cloud-encryption/users/[user-id]/`
4. You should see encrypted files there!

---

## 🔄 Switching Between Local and Dropbox Storage

### Use Dropbox:
```properties
dropbox.enabled=true
dropbox.access-token=YOUR_TOKEN
```

### Use Local Storage:
```properties
dropbox.enabled=false
```

When disabled, files will be stored locally in the `./uploads` directory.

---

## 📁 Dropbox File Structure

Files are organized in Dropbox as:
```
/cloud-encryption/
  └── users/
      └── [user-id]/
          └── enc_[timestamp]_[filename]
```

Example:
```
/cloud-encryption/users/1/enc_1705123456789_document.docx
```

---

## 🔒 Security Notes

1. **Access Token Security:**
   - Never commit access tokens to Git
   - Use environment variables for production
   - Rotate tokens if compromised

2. **File Encryption:**
   - Files are encrypted BEFORE uploading to Dropbox
   - Dropbox only stores encrypted files
   - Your chaos encryption keys are stored securely in the database

3. **Privacy:**
   - Dropbox cannot read your files (they're encrypted)
   - Only your application can decrypt them

---

## 🛠️ Environment Variables (Recommended for Production)

Instead of storing the token in `application.properties`, use environment variables:

1. **Set environment variable:**
   ```bash
   export DROPBOX_ACCESS_TOKEN=your_token_here
   ```

2. **Update `application.properties`:**
   ```properties
   dropbox.access-token=${DROPBOX_ACCESS_TOKEN:}
   ```

---

## ❓ Troubleshooting

### Error: "Dropbox is enabled but access token is not configured"
- **Solution:** Make sure `dropbox.access-token` is set in `application.properties`

### Error: "Failed to upload file to Dropbox"
- **Solution:** 
  - Check your internet connection
  - Verify access token is valid
  - Check Dropbox app permissions

### Files not appearing in Dropbox
- **Solution:**
  - Check the base path: `/cloud-encryption`
  - Verify token has correct permissions
  - Check backend logs for errors

---

## 📝 Summary

✅ **What's Changed:**
- Added Dropbox SDK dependency
- Created `DropboxService` for cloud operations
- Updated `DocumentService` to support Dropbox
- Files can now be stored in Dropbox cloud

✅ **What You Need to Do:**
1. Create Dropbox app
2. Get access token
3. Configure `application.properties`
4. Restart backend server

✅ **Benefits:**
- Cloud storage (no local disk space needed)
- Automatic backups
- Scalable storage
- Files remain encrypted in cloud

---

**Your files will now be stored securely in Dropbox! 🎉**

