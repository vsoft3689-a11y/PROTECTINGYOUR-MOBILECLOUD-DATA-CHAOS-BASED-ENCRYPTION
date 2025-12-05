# 🚨 Quick Fix: Upload Error (403/500)

## Problem
Getting `403 Forbidden` and `500` errors when uploading files.

## ✅ Immediate Solution: Disable Dropbox Temporarily

Let's get uploads working first, then fix Dropbox separately.

### Step 1: Disable Dropbox

Open: `backend/src/main/resources/application.properties`

Change:
```properties
dropbox.enabled=true
```

To:
```properties
dropbox.enabled=false
```

### Step 2: Restart Backend Server

```bash
# Stop server (Ctrl+C)
cd backend
mvn spring-boot:run
```

### Step 3: Try Upload Again

Uploads should now work using local storage!

---

## Why This Happens

The 403/500 errors are likely from:
- Invalid Dropbox access token
- Dropbox API authentication failing
- Network/connectivity issues

By disabling Dropbox, files will be stored locally at:
`D:\encryption\backend\uploads\`

---

## After Upload Works

Once uploads work locally, we can:
1. Fix Dropbox access token
2. Enable Dropbox again
3. Test Dropbox uploads

---

**Try this now - uploads should work immediately!** ✅

