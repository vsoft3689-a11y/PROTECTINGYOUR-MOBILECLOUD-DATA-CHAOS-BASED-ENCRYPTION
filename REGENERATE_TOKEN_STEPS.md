# 🔑 Step-by-Step: Regenerate Dropbox Token

## Quick Guide

### **Step 1: Go to Dropbox Developer Console**

Open this URL in your browser:
```
https://www.dropbox.com/developers/apps
```

---

### **Step 2: Find Your App**

1. You'll see a list of your apps
2. **Click on your app** (the one you created for this project)

---

### **Step 3: Go to Settings**

1. Click **"Settings"** tab in the left menu
2. Scroll down to find **"OAuth 2"** section

---

### **Step 4: Generate New Token**

1. Look for **"Generated access token"** or **"Access tokens"** section
2. You'll see your current token (if any)
3. Click **"Generate"** or **"Regenerate"** button
4. **A new token will appear**
5. **COPY IT IMMEDIATELY!** (You might not see it again)

---

### **Step 5: Update application.properties**

1. **Open:** `backend/src/main/resources/application.properties`

2. **Find this line (around line 27):**
   ```properties
   dropbox.access-token=sl.u.AGLr63tvdQ2V7MVQ5byvzXLjMjnfTI3AWIURkZUC3pT2hOUhDgMSYw2efLmijS6Drp8ePOxDTUjslkeVLInpBLfas6_Gh6BetsFoC-hq
   ```

3. **Replace the entire token with your new one:**
   ```properties
   dropbox.access-token=PASTE_YOUR_NEW_TOKEN_HERE
   ```

4. **Save the file** (Ctrl+S)

---

### **Step 6: Restart Backend Server**

**CRITICAL:** You must restart!

```bash
# Stop your backend server (press Ctrl+C)
# Then start it again:
cd backend
mvn spring-boot:run
```

---

### **Step 7: Test Download**

1. Go to your application
2. Try downloading a file
3. Should work now! ✅

---

## ⚠️ Important Notes

- **Token expires:** Dropbox tokens can expire for security
- **Regenerate when needed:** Just follow these steps
- **Keep token secret:** Don't share your token publicly

---

**After regenerating and restarting, everything should work!** 🎉

