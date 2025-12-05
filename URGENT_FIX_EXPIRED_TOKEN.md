# 🚨 URGENT: Dropbox Token Expired - Fix Now

## Error Message
```
expired_access_token
```

**Your Dropbox access token has expired!**

---

## ✅ Quick Fix (3 Steps)

### **Step 1: Get New Token**

1. **Go to:** https://www.dropbox.com/developers/apps
2. **Click your app**
3. **Settings tab** → Scroll to **"OAuth 2"**
4. **Click "Generate"** (or "Regenerate")
5. **Copy the NEW token**

---

### **Step 2: Update Configuration**

**Open:** `backend/src/main/resources/application.properties`

**Find line 27** and replace the token:

```properties
dropbox.access-token=PASTE_NEW_TOKEN_HERE
```

**Save the file!**

---

### **Step 3: Restart Server**

```bash
# Stop server (Ctrl+C)
cd backend
mvn spring-boot:run
```

---

## ✅ After Fix

- ✅ Downloads will work
- ✅ Uploads will work  
- ✅ Dropbox storage will work

---

**Do these 3 steps now and downloads will work!** 🔑

