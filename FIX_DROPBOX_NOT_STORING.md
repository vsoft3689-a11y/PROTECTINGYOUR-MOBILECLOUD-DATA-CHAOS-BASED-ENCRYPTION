# 🔧 Fix: Dropbox Not Storing Files

## 🎯 Problem

Files are not appearing in Dropbox - they're being stored locally instead.

---

## 🔍 Step 1: Check Backend Logs

**This is the MOST IMPORTANT step!**

### What to Look For:

1. **Open your backend server console** (where you ran `mvn spring-boot:run`)

2. **Look for these messages:**

   **❌ If you see this:**
   ```
   Warning: Dropbox upload failed, falling back to local storage: ...
   ```
   → **Dropbox is failing!** Continue to Step 2.

   **✅ If you DON'T see that:**
   → Files might be uploading successfully. Check Step 4.

3. **Look for Dropbox initialization errors:**
   ```
   WARNING: Dropbox is disabled: ...
   Failed to initialize Dropbox client: ...
   ```

---

## 🔧 Step 2: Check Dropbox Access Token

### **Most Common Issue: Invalid/Expired Token**

### **Fix the Token:**

1. **Go to Dropbox Developer Console:**
   ```
   https://www.dropbox.com/developers/apps
   ```

2. **Click on your app**

3. **Go to "Settings" tab**

4. **Scroll to "OAuth 2" section**

5. **Click "Generate" button** (next to "Generated access token")

6. **Copy the NEW token**

7. **Update `backend/src/main/resources/application.properties`:**
   ```properties
   dropbox.access-token=PASTE_NEW_TOKEN_HERE
   ```

8. **Save the file**

9. **Restart your backend server:**
   ```bash
   # Stop server (Ctrl+C)
   cd backend
   mvn spring-boot:run
   ```

10. **Try uploading a file again**

---

## ✅ Step 3: Verify Dropbox Permissions

Make sure your Dropbox app has the right permissions:

1. **Go to:** https://www.dropbox.com/developers/apps
2. **Click your app**
3. **Go to "Permissions" tab**
4. **Enable these scopes:**
   - ✅ `files.content.write` - Write files
   - ✅ `files.content.read` - Read files
   - ✅ `files.metadata.write` - Modify metadata

5. **If you changed permissions:**
   - **Regenerate the access token** (Step 2)
   - **Restart server**

---

## 🔍 Step 4: Check if Files Are Actually in Dropbox

### **Even if upload succeeds, files might be there!**

1. **Go to Dropbox:** https://www.dropbox.com/home

2. **Use the Search bar** at the top:
   - Type: `cloud-encryption`
   - Press Enter
   - Look for the folder

3. **Or manually navigate:**
   - Look for a folder called `cloud-encryption`
   - Click it
   - Go to: `users` → `[your-user-id]`
   - Your files should be there!

---

## 🚀 Step 5: Test Upload Again

After fixing the token:

1. **Restart backend server**
2. **Upload a NEW file** (old files won't move)
3. **Check backend logs** - should see NO errors
4. **Check Dropbox** - file should appear!

---

## 📋 Quick Checklist

- [ ] Backend server restarted after enabling Dropbox?
- [ ] Dropbox access token regenerated and updated?
- [ ] Dropbox permissions are correct?
- [ ] Checked backend console logs for errors?
- [ ] Searched Dropbox for "cloud-encryption" folder?
- [ ] Uploaded a NEW file after fixing?

---

## 🆘 Still Not Working?

### **Share these with me:**

1. **Backend console output** when you start the server
2. **Backend console output** when you upload a file
3. **Any error messages** you see

---

**Most likely fix: Regenerate Dropbox access token and restart server!** 🔑

