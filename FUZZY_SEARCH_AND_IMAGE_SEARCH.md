# Fuzzy Keyword Search & Image Search Guide

## What is Fuzzy Keyword Search?

**Fuzzy Keyword Search** finds documents even when:
- ✅ You make **typos** in your search
- ✅ You use **similar words** 
- ✅ You don't remember **exact spelling**

### Example:
- Search: **"documen"** (missing 't') → Finds: "document", "documents"
- Search: **"encrytion"** (typo) → Finds: "encryption", "encrypted"  
- Search: **"securty"** (typo) → Finds: "security", "secure"

---

## How Fuzzy Search Works

### 1. **Locality Sensitive Hashing (LSH)**
- Breaks words into small chunks (shingles)
- Example: "document" → ["doc", "ocu", "cum", "ume", "ment"]
- Similar words have similar shingles

### 2. **Fuzzy Matching**
- Finds similar keywords even with typos
- Uses similarity threshold: 60% match = found
- Handles missing/extra characters

### 3. **Ranked Results**
- Results sorted by relevance
- Based on:
  - Keyword frequency in document
  - Number of matching keywords
  - Document size

---

## How to Search After Upload

### For Text Files (PDF, DOC, TXT, etc.)

1. **Upload File**
   - Upload: `project_report.txt` containing "Chaos encryption provides secure data storage"

2. **Search Using Keywords**
   - Type in search box: `encryption`
   - Or: `chaos secure`
   - Or with typo: `encrytion` (still works!)

3. **Results**
   - Finds documents containing your keywords
   - Ranked by relevance

**Example:**
- Upload: `my_notes.txt` with content "Cloud encryption security"
- Search: `encryption` → ✅ Found
- Search: `encrytion` (typo) → ✅ Still found (fuzzy match)
- Search: `cloud security` → ✅ Found (multiple keywords)

---

## Image Search - How It Works Now

### ✅ **Filename-Based Search** (Implemented)

When you upload an **image**, the system extracts keywords from the **filename**:

**Good Filename Examples:**
- `vacation_beach_miami_2024.jpg`
  - Keywords: "vacation", "beach", "miami", "2024"
  - Search: `vacation` → ✅ Finds it
  - Search: `beach` → ✅ Finds it

- `family_birthday_party.jpg`
  - Keywords: "family", "birthday", "party"
  - Search: `birthday` → ✅ Finds it
  - Search: `family` → ✅ Finds it

- `ProjectReportImage2024.png`
  - Keywords: "project", "report", "image", "2024"
  - Search: `project` → ✅ Finds it

**Bad Filename Examples:**
- `IMG_001.jpg` → ❌ No searchable keywords
- `photo.jpg` → ❌ Generic, not helpful
- `image1.png` → ❌ Not descriptive

---

## How to Upload and Search Images

### Step 1: Upload Image with Descriptive Filename

**Best Practice:**
- Use descriptive filenames
- Separate words with underscores `_` or hyphens `-`
- Include relevant details

**Examples:**
- ✅ `vacation_beach_miami_2024.jpg`
- ✅ `birthday-party-family.jpg`
- ✅ `ProjectReportImage.png`
- ❌ `IMG_001.jpg` (not searchable)

### Step 2: Search Using Filename Keywords

After uploading `vacation_beach_miami_2024.jpg`:

1. Type in search box: `vacation`
2. Click "Search"
3. Result: Finds your image!

**You can search:**
- `vacation` → Finds it
- `beach` → Finds it  
- `miami` → Finds it
- `vacat` (typo) → Still finds it (fuzzy match)

---

## Search Examples

### Example 1: Text Document
```
Upload: project_report.txt
Content: "Chaos encryption provides secure data storage"

Search Options:
- "chaos" → ✅ Found
- "encryption" → ✅ Found
- "encrytion" (typo) → ✅ Still found
- "secure storage" → ✅ Found
- "data" → ✅ Found
```

### Example 2: Image File
```
Upload: vacation_beach_miami_2024.jpg

Search Options:
- "vacation" → ✅ Found (from filename)
- "beach" → ✅ Found
- "miami" → ✅ Found
- "vacat" (typo) → ✅ Still found (fuzzy match)
- "2024" → ✅ Found
```

### Example 3: Image with Generic Name
```
Upload: IMG_001.jpg

Problem: No keywords extracted (generic filename)
Solution: Rename file to something descriptive before upload!
```

---

## Tips for Better Search

### ✅ **For Text Files:**
1. System automatically extracts keywords from content
2. Just upload and search works immediately
3. Use words that appear in the document

### ✅ **For Images:**
1. **Use descriptive filenames:**
   - Good: `vacation_beach_miami_2024.jpg`
   - Bad: `IMG_001.jpg`

2. **Separate words with underscores or hyphens:**
   - `family-photo-birthday.jpg`
   - `project_report_image.png`

3. **Include relevant keywords:**
   - Location: `beach`, `miami`, `paris`
   - Event: `birthday`, `wedding`, `vacation`
   - Subject: `family`, `friends`, `dog`

4. **Use camelCase:**
   - `ProjectReportImage.jpg` → Keywords: "project", "report", "image"

---

## Current Features

### ✅ What Works:
- **Text files:** Full content search
- **Images:** Filename-based search
- **Fuzzy matching:** Handles typos
- **Multiple keywords:** Search with multiple words
- **Ranked results:** Best matches first

### 🔜 Coming Soon:
- User tags for images
- OCR (text extraction from images)
- Date-based search
- File type filtering

---

## Quick Reference

| File Type | Keyword Source | Search Works? |
|-----------|---------------|---------------|
| `.txt`, `.doc`, `.pdf` | File content | ✅ Yes |
| `.jpg`, `.png`, `.gif` | Filename | ✅ Yes |
| Generic filenames | None | ❌ No |

---

## How the System Handles Images

### When You Upload an Image:

1. **File is encrypted** using chaos-based encryption
2. **Filename is analyzed** for keywords:
   - Splits on: `_`, `-`, spaces, camelCase
   - Filters out: numbers, short words, common terms
3. **Keywords are indexed** for search
4. **File is stored** encrypted in cloud

### When You Search:

1. **Your search query** is analyzed
2. **Keywords extracted** from your query
3. **Fuzzy matching** finds similar keywords
4. **Documents ranked** by relevance
5. **Results displayed** sorted by best match

---

## Summary

✅ **Fuzzy search** = Find documents even with typos  
✅ **Text files** = Search by content automatically  
✅ **Images** = Search by filename keywords  
✅ **Use descriptive filenames** for better image search

**Remember:** For images, the filename is your search index! Make it descriptive!

