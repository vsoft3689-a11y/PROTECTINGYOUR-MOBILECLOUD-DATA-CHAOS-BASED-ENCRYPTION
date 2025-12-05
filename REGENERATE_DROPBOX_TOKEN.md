# 🔑 Step-by-Step: Regenerate Dropbox Token

## Quick Guide

### **Step 1: Go to Dropbox Developer Console**
```
https://www.dropbox.com/developers/apps
```

### **Step 2: Click on Your App**
- Find your app in the list
- Click on it

### **Step 3: Go to Settings Tab**
- Click "Settings" in the left menu

### **Step 4: Find "OAuth 2" Section**
- Scroll down to "OAuth 2"
- Look for "Generated access token"

### **Step 5: Generate New Token**
- Click "Generate" button
- **IMPORTANT:** Copy the new token immediately!

### **Step 6: Update application.properties**

Open: `backend/src/main/resources/application.properties`

Find this line:
```properties
dropbox.access-token=sl.u.AGLr63tvdQ2V7MVQ5byvzXLjMjnfTI3AWIURkZUC3pT2hOUhDgMSYw2efLmijS6Drp8ePOxDTUjslkeVLInpBLfas6_Gh6BetsFoC-hq
```

Replace with:
```properties
dropbox.access-token=YOUR_NEW_TOKEN_HERE
```

Save the file!

### **Step 7: Restart Backend Server**

**CRITICAL:** You MUST restart the server!

```bash
# Stop the server (Ctrl+C)
cd backend
mvn spring-boot:run
```

### **Step 8: Test Upload**

1. Upload a NEW file
2. Check backend logs - should see NO errors
3. Check Dropbox for `cloud-encryption` folder

---

**This should fix it!** ✅

