# 📍 Where Your Data Will Be Stored in Dropbox

## Dropbox Storage Location

### **Current Configuration:**
- **Base Path:** `/cloud-encryption`
- **Your App Name:** "Bhagath"

---

## 📁 Folder Structure in Dropbox

When you enable Dropbox storage, your encrypted files will be organized like this:

```
Dropbox Root/
└── cloud-encryption/              ← Base folder (configured in application.properties)
    └── users/
        └── [user-id]/             ← Each user has their own folder
            ├── enc_1_1705123456789_document1.docx
            ├── enc_1_1705123457890_document2.pdf
            ├── enc_2_1705123458901_image.jpg
            └── ...
```

---

## 📋 Example File Paths

### **Example 1: User ID = 1**
- **File:** `Software Requirements Specification.docx`
- **Stored in Dropbox as:**
  ```
  /cloud-encryption/users/1/enc_1_1705123456789_Software Requirements Specification.docx
  ```

### **Example 2: User ID = 2**
- **File:** `road img.webp`
- **Stored in Dropbox as:**
  ```
  /cloud-encryption/users/2/enc_2_1705123457890_road img.webp
  ```

---

## 🔍 How to Find Your Files in Dropbox

### **Step-by-Step:**

1. **Open Dropbox** (web or desktop app)
2. **Navigate to:** `/cloud-encryption/`
3. **Go inside:** `users/` folder
4. **Find your folder:** `[your-user-id]/`
5. **See your encrypted files:** Files starting with `enc_`

---

## 📊 Current Status

**Right Now:**
- ✅ Dropbox is **configured** but **disabled** (`dropbox.enabled=false`)
- ✅ Files are stored **locally** in `./uploads` directory
- ✅ Access token is saved in `application.properties`

**When You Enable Dropbox:**
- Files will be stored in: `/cloud-encryption/users/[user-id]/`
- All files will be **encrypted** before uploading
- Files remain **private and secure**

---

## 🔐 Security Notes

1. **Files are encrypted BEFORE uploading** to Dropbox
2. **Dropbox cannot read your files** - they're encrypted
3. **Only your application can decrypt** them using the chaos keys
4. **File names are prefixed with `enc_`** to indicate encryption

---

## 🎯 Where to Check in Dropbox

### **Desktop App:**
1. Open Dropbox folder on your computer
2. Navigate to: `Dropbox > cloud-encryption > users > [user-id]`

### **Web Interface:**
1. Go to https://www.dropbox.com
2. Click on "Files" in left sidebar
3. Navigate to: `cloud-encryption > users > [user-id]`

### **Mobile App:**
1. Open Dropbox app
2. Go to Files
3. Navigate to: `cloud-encryption > users > [user-id]`

---

## 📝 Configuration Details

**In `application.properties`:**
```properties
dropbox.base-path=/cloud-encryption
```

This means:
- All files start from `/cloud-encryption` folder
- Each user gets their own subfolder: `users/[user-id]/`
- Files are named: `enc_[user-id]_[timestamp]_[original-name]`

---

## 💡 Summary

**Storage Location:**
```
/cloud-encryption/users/[YOUR_USER_ID]/enc_[files]
```

**Example:**
```
/cloud-encryption/users/1/enc_1_1705123456789_document.docx
```

**All files are:**
- ✅ Encrypted before upload
- ✅ Organized by user ID
- ✅ Stored securely in your Dropbox account

---

**Note:** Currently Dropbox is disabled, so files are stored locally. When enabled, they'll appear in the `/cloud-encryption/` folder in your Dropbox!

