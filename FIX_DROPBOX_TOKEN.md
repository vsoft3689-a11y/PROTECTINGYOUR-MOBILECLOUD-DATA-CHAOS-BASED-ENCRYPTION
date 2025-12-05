# 🔧 Fix Dropbox Expired Token Error

## ❌ Error Message:
```
Download failed: {"error_summary": "expired_access_token/...", "error": {".tag": "expired_access_token"}}
```

## ✅ Quick Fix Steps:

### **Step 1: Generate New Token**

1. **Open Dropbox Developer Console:**
   ```
   https://www.dropbox.com/developers/apps
   ```

2. **Login to your Dropbox account**

3. **Click on your app** (the one you created for this project)

4. **Go to "Settings" tab**

5. **Scroll to "OAuth 2" section**

6. **Find "Generated access token" section**

7. **Click "Generate" or "Regenerate" button**

8. **COPY THE NEW TOKEN** (it's very long - copy the entire thing!)

---

### **Step 2: Update Configuration**

1. **Open:** `backend/src/main/resources/application.properties`

2. **Find line 27:**
   ```properties
   dropbox.access-token=sl.u.AGKp-tEAUABBSi8BCVlEuMRUb1xERgIwYFFcKeHMiapWYHSW_Dc44YtZ_Bgy3cwZS-oCsNDKouiZNbhNDrfpNiWxzB1fp9niy_mzQ0rfHtSjiiT4RygNzZiFOFpvDvjJvDaMMv8PrNGJPkMx8ctQ1UZL0Zf_hgN_xGN1sJxtFUQJKfiURcqLZ4UqyGG3oQ-FzRuwb8JhJrlbSUgEBdrRz1lMgqsU3fF8C14NFvBK1tTyd0vvk_El6DHG3pH3ZA3yigWVTvAzJuRfceoeKPwZAXcYhvo3vOHF2ZzhyUcrWAREAoIDsYXLTAMQKr9z7IHx9TRVosoNlovaad6n0fpaL6SAnay3khoo9aM00qlpkggKjDv6JUEK_MtSUPnZMorVIk_DgkEcLHGugsvXX3qxwycJFTVCg7SnYiDOPucFzOqSK3gy3UdfIDlibcesIr7hKsq97_pPjkdtj9LCtdz-4fyuXxbL34aTA8JyxtQBo_X40RO9ebI1HZU24e7zVnnk8oNzIR87w86EpNBttAqZtA9LGuSTbMBIo0_J0UIwMR1xRSx3HRaRhTt82M45wmF2720hOwIfVo3fC8GA3nSmEBy6fQdQjC11deVz0Pr8cqe69p6GGTicJ5wW8axO6tCFmkigJSmxJC8qCg_h0hoQtn_FOSjjcur6VlGs8imvDP_xpXpCI_UpcVVC8brLLzkRpexWa4TmTYyES3D2B6W4lD4e8PNUskaxxKKpt-lhFAemfI12Z9Y-w7wD-7vE-l4WdiQLjtOLXHK15KgCUjcTeJsoVHmU6Re5bsY3C6uKaf0L-SA__WPmbCM0NSYUfj4WtY0pzVdHeAXFqPtHlXrXfheKZ8GNCpHQJXy0wqKWUmwclzjs9nZnW9IQAbRyxg9wOBHIOxmLQSjZIYJEdAsXdBi1cz0O58cYv5ApAp4UcbGu4QKZalBWe1M6x5NH7JV_dv8tOmGg0R-dzw7E6T3LOMKpqRfhIxD4OUuqnmx6kmiPLqMETQRR8Hlkg0YoXGMqZNKH92Mthv1q_Ugogv3Gzgx6Z3FBM5-wFthy32CLzF3MpfaJHL3lxu6w7cSqu2gm-j0I0aJNgM073sKJyrPyMrfoUDMVVl30JmI9xGEP5FmOolQbj54Z0kPohPKqQr5VDbeXPkj4mVmGCeYiDN_-h9xyoIYUqRt2J0D3e-N0pk_bdD82vOtfxo-VWC_0nYLv_wTSCpEDH1iuTk3gEPShFfikZK35ycLfGuMUxlwzJ0KXicyYmYsAFJWfK_bmgwU8nVOE2SG5SvcQhvFwtcE7LPhbEwrszknNO-x9fA4lspMWAbKzAFD7BdevXaj_D4U6QWJJzArIGhv5QUAQ3x2qUsJnwxHzKoORfeeXOPoM-rLHLV2pEC66aigR0J05UkJzBaJOwJG9DyrZOWJoghRXYIrMX8SN5Qck4UAFbomrglRopWIS6ixl1nAiq9ynD9ksGeI
   ```

3. **Replace with your new token:**
   ```properties
   dropbox.access-token=YOUR_NEW_TOKEN_HERE
   ```

4. **Save the file** (Ctrl+S)

---

### **Step 3: Restart Backend Server** ⚠️ IMPORTANT

**You MUST restart the backend server for changes to take effect!**

1. **Stop the backend server:**
   - Go to the terminal where backend is running
   - Press `Ctrl+C`

2. **Start the backend server again:**
   ```bash
   cd backend
   mvn spring-boot:run
   ```

---

### **Step 4: Test**

1. **Try to download a file again**
2. **Should work now!** ✅

---

## 💡 Tips

- **Token is very long** - make sure you copy the ENTIRE token (it starts with `sl.u.` and is very long)
- **Token expires** - you may need to regenerate it periodically
- **Keep token secret** - don't share it publicly

---

**After following these steps, Dropbox downloads should work!** 🚀

