# 🔍 How to Find Your Files in Dropbox

## 📍 Files Are in a Specific Folder

Your files are **NOT** in "All files" root. They're stored in a special folder called `cloud-encryption`.

---

## 🗂️ Where to Look

Your files are stored at:
```
Dropbox → All files → cloud-encryption → users → [your-user-id]
```

---

## 🧭 Step-by-Step Navigation

### **Method 1: Navigate Through Folders**

1. **In Dropbox "All files" view** (where you are now)
2. **Look for a folder named:** `cloud-encryption`
   - If you see it → Click on it
   - If you don't see it → The folder will be created when you upload your first file

3. **Inside `cloud-encryption`, look for:** `users` folder
4. **Inside `users`, look for:** A folder with your user ID (like `1`, `2`, etc.)
5. **Inside your user folder:** Your encrypted files will be there!

---

### **Method 2: Use Search**

1. **Click the "Search" bar** at the top
2. **Type:** `cloud-encryption`
3. **Look for the folder** and click it
4. **Navigate:** `users` → `[your-user-id]` → your files

---

### **Method 3: Check Folders List**

1. **Look at the left sidebar**
2. **Click "Folders"** section
3. **Look for:** `cloud-encryption` folder
4. **Expand it** to see: `users` → `[your-user-id]`

---

## ⚠️ Why It Looks Empty

### **If "All files" is empty:**

1. ✅ **Files are in a subfolder** - not in root
2. ✅ **Look for `cloud-encryption` folder** - that's where they are
3. ✅ **Folder might not exist yet** - will be created on first upload

---

## 🎯 Quick Test

### **To Verify Dropbox is Working:**

1. **Restart your backend server** (if you haven't already)
   ```bash
   cd backend
   mvn spring-boot:run
   ```

2. **Upload a NEW file** through your application
3. **Wait a few seconds**
4. **Refresh Dropbox page** (F5)
5. **Look for `cloud-encryption` folder** - it should appear!

---

## 📁 Expected Structure

After uploading, you should see:

```
All files
└── cloud-encryption/          ← LOOK FOR THIS!
    └── users/
        └── 1/                 ← Your user ID
            ├── enc_1_1234567890_file1.docx
            ├── enc_1_1234567891_file2.pdf
            └── ...
```

---

## ✅ What to Do Now

1. **Check if `cloud-encryption` folder exists**
   - If YES → Click it and navigate to your files
   - If NO → Upload a new file first (folder will be created)

2. **Restart backend server** (if not done yet)
3. **Upload a test file**
4. **Refresh Dropbox and look for `cloud-encryption` folder**

---

## 🔍 Still Can't Find Files?

### **Check Backend Logs:**

When you upload, check your backend console:
- ✅ If you see: "Warning: Dropbox upload failed..." → File is in local storage
- ✅ If no error → File should be in Dropbox

### **Local Storage Fallback:**

If Dropbox upload fails, files are automatically saved at:
```
D:\encryption\backend\uploads\
```

---

**Look for the `cloud-encryption` folder - that's where your files are!** 📁

