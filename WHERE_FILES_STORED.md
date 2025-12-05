# 📁 Where Are Your Uploaded Files Stored?

## ✅ Current Storage Location

Since Dropbox is currently **disabled** (to avoid upload errors), your files are stored **locally** on your computer.

### **Storage Path:**

```
D:\encryption\backend\uploads\
```

---

## 🔍 How to View Your Files

### **Method 1: Windows File Explorer**

1. Open **File Explorer** (Windows key + E)
2. Navigate to:
   ```
   D:\encryption\backend\uploads\
   ```
3. You'll see your encrypted files there!

**File naming format:**
- Files are stored with names like: `enc_1_1705123456789_document.docx`
- `enc_` = encrypted
- `1` = your user ID
- `1705123456789` = timestamp
- `document.docx` = original file extension

---

### **Method 2: Check via Command Line**

Open PowerShell or Command Prompt and run:

```powershell
cd D:\encryption\backend\uploads
dir
```

Or:

```powershell
Get-ChildItem D:\encryption\backend\uploads
```

---

## 🔒 Important Notes

### **Files Are Encrypted!**

⚠️ **Your files are encrypted** and cannot be opened directly!

- They're encrypted using **chaos-based encryption**
- Only your application can decrypt them
- Download via the application to get the decrypted version

### **Why Encrypted Names?**

- Security: Original filenames are hidden
- Organization: Each user's files are identified by user ID
- Timestamps: Help prevent filename conflicts

---

## 📊 Example Files

If you uploaded:
- `Automation of Tollgate System Readme.docx`

It's stored as:
- `enc_[USER_ID]_[TIMESTAMP]_Readme.docx`

Example:
```
D:\encryption\backend\uploads\enc_1_1705123456789_Readme.docx
```

---

## 🌐 If Dropbox Was Enabled

If you re-enable Dropbox later, files would be stored at:

**Dropbox Cloud:**
```
Dropbox → cloud-encryption → users → [your-user-id] → [encrypted-files]
```

**Local Backup:**
```
D:\encryption\backend\uploads\  (still created as backup)
```

---

## ✅ Summary

- **Current Location:** `D:\encryption\backend\uploads\`
- **Status:** Files are encrypted
- **View Files:** Use File Explorer or command line
- **Download Decrypted:** Use the "Download" button in your application

---

## 🔍 Quick Access

**Direct Path:**
```
D:\encryption\backend\uploads
```

**Or navigate from your project:**
```
encryption → backend → uploads
```

**Your files are safe and stored locally on your computer!** 💾

