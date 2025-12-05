# Fuzzy Keyword Search - Complete Guide

## What is Fuzzy Keyword Search?

**Fuzzy Keyword Search** is a search technique that finds documents even when:
- You make typos in your search query
- Keywords have slight variations
- You don't remember the exact spelling

### Example:

If you search for: **"documen"** (missing 't')
- It will find documents containing: "document", "documents", "documentation"

If you search for: **"encrytion"** (typo: missing 'p')
- It will find documents containing: "encryption", "encrypted"

---

## How It Works in This System

### 1. **Locality Sensitive Hashing (LSH)**
- Uses shingles (n-grams) to break words into smaller chunks
- Example: "document" → ["doc", "ocu", "cum", "ume", "ment"]
- Similar words have similar shingles

### 2. **Fuzzy Matching**
- Finds similar keywords even with typos
- Uses Jaccard similarity to measure word similarity
- Threshold: 60% similarity = match

### 3. **Ranked Results**
- Documents are ranked by relevance
- Factors:
  - Keyword frequency in document
  - How many keywords matched
  - Document size

---

## Current Search Capabilities

### ✅ Text Files (Currently Supported)
When you upload a **text file** (`.txt`, `.doc`, `.pdf`, etc.):
1. System extracts keywords from file content
2. Keywords are indexed for search
3. You can search using any words from the file

**Example:**
- Upload: `report.txt` containing "encryption security data"
- Search: "encrypt" → Finds the file (fuzzy match)
- Search: "security" → Finds the file (exact match)

---

## Image Search - Current Limitation

### ❌ Current Problem:
**Images don't have extractable text content**, so:
- No keywords are extracted from image files
- Image files are encrypted and stored
- But you **cannot search** for them using keywords

---

## Solution: Enhanced Image Search

I'll enhance the system to support image search by:

### Option 1: Filename-Based Search (Simple)
- Extract keywords from image filename
- Example: `vacation_beach_photo.jpg` → keywords: "vacation", "beach", "photo"

### Option 2: User Tags (Better)
- Allow users to add tags/descriptions when uploading images
- Store tags as keywords for search

### Option 3: OCR (Advanced)
- Extract text from images using OCR (Optical Character Recognition)
- Index extracted text for search

Let me implement Option 1 + Option 2 for you!

