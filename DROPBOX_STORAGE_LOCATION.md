# 📦 Where Data is Stored in Your Dropbox

## Your Dropbox App: "Bhagath"

When Dropbox is enabled, your encrypted files will be stored in this location:

---

## 📍 Storage Path Structure

```
Your Dropbox Account
└── cloud-encryption/           ← Main folder (configured in application.properties)
    └── users/
        └── [user-id]/         ← Each user has a separate folder
            └── enc_*.docx     ← Encrypted files
```

---

## 🔍 Exact Path Example

**Configuration:**
- Base Path: `/cloud-encryption`
- User ID: `1`
- File: `document.docx`

**Full Dropbox Path:**
```
/cloud-encryption/users/1/enc_1_1705123456789_document.docx
```

---

## 📂 How Files Are Organized

### **Folder Structure:**

```
cloud-encryption/
├── users/
│   ├── 1/                     ← User ID 1's files
│   │   ├── enc_1_timestamp_file1.docx
│   │   ├── enc_1_timestamp_file2.pdf
│   │   └── enc_1_timestamp_file3.jpg
│   │
│   ├── 2/                     ← User ID 2's files
│   │   ├── enc_2_timestamp_file1.docx
│   │   └── ...
│   │
│   └── 3/                     ← User ID 3's files
│       └── ...
```

---

## 🎯 Current Status

**Right Now:**
- Dropbox: **DISABLED** (`dropbox.enabled=false`)
- Files stored: **Locally** in `D:\encryption\backend\uploads\`

**When Enabled:**
- Files stored: **Dropbox** at `/cloud-encryption/users/[user-id]/`

---

## ✅ To See Files in Dropbox

### **Method 1: Dropbox Web**
1. Go to: https://www.dropbox.com
2. Login to your account (bhagathsinghthakur7391@gmail.com)
3. Click "Files" in left sidebar
4. Navigate to: `cloud-encryption > users > [your-user-id]`

### **Method 2: Dropbox Desktop App**
1. Open Dropbox folder on your computer
2. Go to: `cloud-encryption > users > [your-user-id]`

### **Method 3: Dropbox Mobile App**
1. Open Dropbox app
2. Navigate to: Files > cloud-encryption > users > [your-user-id]

---

## 📝 Important Notes

1. **Files are ENCRYPTED** before uploading to Dropbox
2. **Dropbox cannot read** your files (they're encrypted)
3. **Only your app** can decrypt them using chaos keys
4. **Each user** has their own folder for privacy

---

## 🔧 Configuration

**Your current settings:**
- Base Path: `/cloud-encryption`
- Status: Disabled (files stored locally)
- Access Token: Configured ✅

---

**When you enable Dropbox, your files will appear in `/cloud-encryption/users/[user-id]/` folder!** 📦

