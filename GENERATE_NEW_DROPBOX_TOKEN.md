# 🔑 Generate New Dropbox Token - Step by Step

## 🎯 Quick Steps

### **Step 1: Go to Dropbox Developer Console**

Open this URL in your browser:
```
https://www.dropbox.com/developers/apps
```

---

### **Step 2: Find Your App**

1. You'll see a list of your Dropbox apps
2. **Click on your app** (the one you created for this project)
3. It will open the app settings

---

### **Step 3: Go to Settings Tab**

1. Click **"Settings"** in the left menu
2. Scroll down to find **"OAuth 2"** section

---

### **Step 4: Generate New Access Token**

1. Look for **"Generated access token"** or **"Access tokens"** section
2. You'll see your current token (if any)
3. Click **"Generate"** or **"Regenerate"** button
4. **A new token will appear**
5. **COPY IT IMMEDIATELY!** ⚠️ (You might not see it again)

---

### **Step 5: Update application.properties**

1. **Open:** `backend/src/main/resources/application.properties`

2. **Find line 27:**
   ```properties
   dropbox.access-token=sl.u.AGJu7S5s5T2OgzuK0FaULjF6Fnx3JDEW0uOSqq_-AHPaqC5vtv1T6IrEfrWup4NoQY9q36iqUDXYo-KOP4CVJUG-uMy0_kh-32wJrGc5DV9S38pyqkx3Bryj9eWewpg8h6hqora90fK4yEPlHWpEt_01vrCQRNq5dzhvh5dfbYCT1Yl9ZxwqR62gJuMZxJHzaelp0Vm3IVEMRYhR6S6u6gx4KVJJMnyhB8J2MOWnStVDKpIWsCcS0Dn2Ff4NFomQ6WfDl0TOWfOLmrZfZyzXoA2kx8ASxzIfUb6yDEFlPL8d7GrYYgt6wUeGV42OSLLROhvnwF17ThWykjHZehLqiZKNpF8kCLDAu60bK-aqd9_KSVw211pkfe6HS2otw3qGwHKLeY2awTpVEeolM9MhmpJvHpcXuAuWBo8Ko8m9tXXZwZPelPjLpY8pIIaW8nRaTNMNprXti1xdS8JMuOEhT5BiWGLgXuzYLqOc45Ji_AzJXgD6xqIBhRhVlaP9AlsyNa8Nhnd7L9ATWLulCcIblo-SBUiP2kVgrfzovaYXe3OWShQoLqT3o922GonsXLGiB6gxN41KJy0opG_hnJW4qLRI6Zh8ndJEy92h-nDyDwHxzTGl8Z-meoIlQMnEUMMz5EB7Kf7_2pv3BcNBCoAjFnIBoz11zRNVAobZl9OKbMtKuj8wOVoRn1RLZ1wveift7xiLVdNY7qWx03X81nzH4sZT5MfW3LIB-AAZNSE_RgSLMYn5DgFZH5JcJ1mjXHftKzoALSjrzFq9RvpVL1iXERgfEuaYIJ8mkIlU5JeOOhhLp851eryHAVVDNQUv-0n_pIcn4MiK5s-429zD7dE2iL6AV1P0MYI5AbtxGRZ0How3UY09aw7XWcg48YvfFT-Bvu1a5iacO0P8TOtYK7O3gEfCSDrc7MGtlxrK1MUhWwtEU7AlF4wNltvD3hjtrCYHSsEKASaOLUNTwFLFflTiU29m1xvfSD9ckwcxxjdeEOSLirl729yiRnsosWPjCmkNps43odI67vB9I8_9UUhLw34oMgSH1dnbr7otQkH64I_JIE9lAyUxkSllniQsQ-yo0Kx_3qgYsbRdigpS19BrRGrp0PJTWr3NbllO-wjIjp-jW5i77ExrbFduLTfCjG7kMMAmIOzqwVKW3iIlSPcoP2htsyKrKcizC2vLyP6jMUtuhkUjlLVb22kIO9EdSfYsM2NjFYBYK-6v9NxEyR31OM-_6XfoDccYOw9mHxqdbACCqG6wSMvm7xqty8lQBmSjnAC0DG5S4iOs2_3TpTzmZuXQJd2EZl1O4fA71ZeyWo9eKafiJbmpF2CKbBy7bFwdr50D7sRbR7YbHRlqNU1cCD4_MH33lSvtVJPELTtnVOt_kr8ND10HwqbMw7x-V1epeTau0mGJ8zSpGi1r6VpAJdbN0KHgyguGanUWNKFEeqiZsWVmFtJC64jMetTeL3UHg3w
   ```

3. **Replace the entire token** with your new token:
   ```properties
   dropbox.access-token=YOUR_NEW_TOKEN_HERE
   ```

4. **Save the file** (Ctrl+S)

---

### **Step 6: Restart Backend Server** ⭐ CRITICAL

**You MUST restart the server for changes to take effect!**

```bash
# Stop your backend server (press Ctrl+C)
# Then start it again:
cd backend
mvn spring-boot:run
```

---

### **Step 7: Test Upload**

1. **Upload a NEW file** through your application
2. **Check backend console** - should see NO errors
3. **Check Dropbox** - file should appear in `cloud-encryption` folder

---

## ⚠️ Important Notes

- **Token is long:** Make sure you copy the ENTIRE token
- **Token is secret:** Don't share it publicly
- **Token expires:** You may need to regenerate periodically

---

## ✅ After Regenerating Token

- ✅ Dropbox uploads will work
- ✅ Files will be stored in Dropbox
- ✅ Downloads will work

---

**Follow these steps to generate a new token and get Dropbox working!** 🔑

