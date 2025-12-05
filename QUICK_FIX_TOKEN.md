# 🚨 QUICK FIX: Dropbox Token Expired

## ✅ 3 Simple Steps:

### 1️⃣ Generate New Token
- Go to: https://www.dropbox.com/developers/apps
- Click your app → Settings → OAuth 2
- Click "Generate" or "Regenerate"
- **COPY THE ENTIRE TOKEN**

### 2️⃣ Update Config
- Open: `backend/src/main/resources/application.properties`
- Find line 27: `dropbox.access-token=...`
- Replace with: `dropbox.access-token=YOUR_NEW_TOKEN`
- **Save file**

### 3️⃣ Restart Backend
- Stop server: `Ctrl+C`
- Start again: `cd backend` then `mvn spring-boot:run`

**Done! Downloads will work now.** ✅

