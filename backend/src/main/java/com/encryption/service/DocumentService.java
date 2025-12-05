package com.encryption.service;

import com.encryption.entity.*;
import com.encryption.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final KeywordRepository keywordRepository;
    private final DocumentKeywordRepository documentKeywordRepository;
    private final RankingIndexRepository rankingIndexRepository;
    private final ChaosEncryptionService encryptionService;
    private final LSHService lshService;
    private final RankingService rankingService;
    private final DropboxService dropboxService;
    private final String uploadDir;
    private final boolean useDropbox;

    public DocumentService(DocumentRepository documentRepository,
                          KeywordRepository keywordRepository,
                          DocumentKeywordRepository documentKeywordRepository,
                          RankingIndexRepository rankingIndexRepository,
                          ChaosEncryptionService encryptionService,
                          LSHService lshService,
                          RankingService rankingService,
                          @Autowired(required = false) DropboxService dropboxService,
                          @Value("${file.upload-dir}") String uploadDir,
                          @Value("${dropbox.enabled:false}") boolean useDropbox) {
        this.documentRepository = documentRepository;
        this.keywordRepository = keywordRepository;
        this.documentKeywordRepository = documentKeywordRepository;
        this.rankingIndexRepository = rankingIndexRepository;
        this.encryptionService = encryptionService;
        this.lshService = lshService;
        this.rankingService = rankingService;
        this.dropboxService = dropboxService;
        this.uploadDir = uploadDir;
        this.useDropbox = useDropbox;
        
        // Create upload directory if it doesn't exist
        try {
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create upload directory", e);
        }
    }

    public Document uploadDocument(MultipartFile file, User user, String manualKeywords) throws IOException {
        // Generate chaos key
        String chaosKey = encryptionService.generateDynamicKey(
                user.getUsername(), System.currentTimeMillis());

        // Read file content
        byte[] fileContent = file.getBytes();

        // Encrypt file
        byte[] encryptedContent;
        try {
            encryptedContent = encryptionService.encrypt(fileContent, chaosKey);
        } catch (Exception e) {
            throw new IOException("Encryption failed: " + e.getMessage(), e);
        }

        // Generate unique file name
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf('.'));
        String uniqueFileName = user.getId() + "_" + System.currentTimeMillis() + fileExtension;
        String encryptedFileName = "enc_" + uniqueFileName;

        String encryptedFilePath;
        
        // Save encrypted file to Dropbox or local file system
        if (useDropbox && dropboxService != null && dropboxService.isEnabled()) {
            // Try to store in Dropbox first
            String dropboxPath = "users/" + user.getId() + "/" + encryptedFileName;
            try {
                encryptedFilePath = dropboxService.uploadFile(dropboxPath, encryptedContent);
            } catch (Exception e) {
                // Dropbox upload failed - fallback to local storage
                System.err.println("Warning: Dropbox upload failed, falling back to local storage: " + e.getMessage());
                e.printStackTrace();
                
                // Fall back to local storage
                Path encryptedPath = Paths.get(uploadDir, encryptedFileName);
                Files.write(encryptedPath, encryptedContent);
                encryptedFilePath = encryptedPath.toString();
            }
        } else {
            // Store locally
            Path encryptedPath = Paths.get(uploadDir, encryptedFileName);
            Files.write(encryptedPath, encryptedContent);
            encryptedFilePath = encryptedPath.toString();
        }

        // Create document entity
        Document document = new Document();
        document.setFileName(originalFileName);
        document.setFilePath(originalFileName); // Store original filename
        document.setEncryptedFilePath(encryptedFilePath); // Store Dropbox path or local file path
        document.setFileSize(file.getSize());
        document.setMimeType(file.getContentType());
        document.setManualKeywords(manualKeywords); // Store manual keywords
        document.setChaosKey(chaosKey);
        document.setUser(user);

        document = documentRepository.save(document);

        // Extract and index keywords
        List<String> keywords = new ArrayList<>();
        
        // Add manual keywords first (they have higher priority for search)
        if (manualKeywords != null && !manualKeywords.trim().isEmpty()) {
            String[] manualKeywordsArray = manualKeywords.split(",");
            for (String keyword : manualKeywordsArray) {
                String trimmed = keyword.trim().toLowerCase();
                if (!trimmed.isEmpty()) {
                    keywords.add(trimmed);
                }
            }
        }
        
        if (isTextFile(document.getMimeType(), document.getFileName())) {
            // For text files: extract keywords from file content
            try {
                String content = new String(fileContent, StandardCharsets.UTF_8);
                keywords.addAll(lshService.extractKeywords(content));
            } catch (Exception e) {
                // If text extraction fails, skip
            }
        }
        
        // For all files (including images): extract keywords from filename (lower priority)
        List<String> filenameKeywords = extractKeywordsFromFilename(document.getFileName());
        keywords.addAll(filenameKeywords);
        
        // Index all keywords
        if (!keywords.isEmpty()) {
            indexDocumentKeywords(document, keywords);
        }

        return document;
    }

    private void indexDocumentKeywords(Document document, List<String> keywordStrings) {
        List<Keyword> keywords = new ArrayList<>();
        List<DocumentKeyword> documentKeywords = new ArrayList<>();

        // Count keyword frequencies
        java.util.Map<String, Integer> keywordCounts = new java.util.HashMap<>();
        for (String keywordStr : keywordStrings) {
            keywordCounts.put(keywordStr, keywordCounts.getOrDefault(keywordStr, 0) + 1);
        }

        // Create or get keywords
        for (java.util.Map.Entry<String, Integer> entry : keywordCounts.entrySet()) {
            String keywordStr = entry.getKey();
            int frequency = entry.getValue();

            Keyword keyword = keywordRepository.findByWord(keywordStr)
                    .orElseGet(() -> {
                        Keyword newKeyword = new Keyword();
                        newKeyword.setWord(keywordStr);
                        newKeyword.setLshHash(lshService.generateLSHHash(keywordStr));
                        return keywordRepository.save(newKeyword);
                    });

            keywords.add(keyword);

            DocumentKeyword docKeyword = new DocumentKeyword();
            docKeyword.setDocument(document);
            docKeyword.setKeyword(keyword);
            docKeyword.setFrequency(frequency);
            docKeyword.setRelevanceScore(frequency * 1.0);
            documentKeywords.add(docKeyword);
        }

        documentKeywordRepository.saveAll(documentKeywords);

        // Build ranking index - pass documentKeywords map for efficiency
        if (!keywords.isEmpty()) {
            java.util.Map<Long, Integer> keywordFrequencyMap = new java.util.HashMap<>();
            for (DocumentKeyword dk : documentKeywords) {
                keywordFrequencyMap.put(dk.getKeyword().getId(), dk.getFrequency());
            }
            rankingService.buildRankingIndex(document, keywords, keywordFrequencyMap);
        }
    }

    public List<Document> getUserDocuments(Long userId) {
        return documentRepository.findByUserId(userId);
    }

    public Optional<Document> getDocument(Long documentId, Long userId) {
        Optional<Document> doc = documentRepository.findById(documentId);
        if (doc.isPresent()) {
            // If userId is null, return document (for access check)
            // If userId provided, only return if owner
            if (userId == null || doc.get().getUser().getId().equals(userId)) {
                return doc;
            }
        }
        return Optional.empty();
    }
    
    public Optional<Document> getDocumentById(Long documentId) {
        return documentRepository.findById(documentId);
    }

    public byte[] decryptDocument(Document document) throws Exception {
        // Read from Dropbox or local file system
        byte[] encryptedContent;
        
        String filePath = document.getEncryptedFilePath();
        
        try {
            if (useDropbox && dropboxService != null && dropboxService.isEnabled() && 
                filePath != null && filePath.startsWith("/cloud-encryption")) {
                // Path starts with "/cloud-encryption" indicates Dropbox path
                encryptedContent = dropboxService.downloadFile(filePath);
            } else {
                // Local file system
                Path localPath = Paths.get(filePath);
                if (!Files.exists(localPath)) {
                    throw new IOException("File not found at path: " + filePath);
                }
                encryptedContent = Files.readAllBytes(localPath);
            }
            
            // Decrypt the file content
            if (document.getChaosKey() == null || document.getChaosKey().isEmpty()) {
                throw new Exception("Encryption key is missing for document: " + document.getId());
            }
            
            return encryptionService.decrypt(encryptedContent, document.getChaosKey());
        } catch (Exception e) {
            throw new Exception("Failed to decrypt document: " + e.getMessage() + 
                " (FilePath: " + filePath + ")", e);
        }
    }

    public void deleteDocument(Long documentId, Long userId) throws IOException {
        Optional<Document> docOpt = documentRepository.findById(documentId);
        if (docOpt.isPresent()) {
            Document doc = docOpt.get();
            if (doc.getUser().getId().equals(userId)) {
                // Delete ranking indices first (not in cascade)
                rankingIndexRepository.deleteByDocumentId(documentId);
                
                // Delete encrypted file from Dropbox or local file system
                if (useDropbox && dropboxService != null && dropboxService.isEnabled() && 
                    doc.getEncryptedFilePath().startsWith("/cloud-encryption")) {
                    // Path starts with "/cloud-encryption" indicates Dropbox path
                    try {
                        dropboxService.deleteFile(doc.getEncryptedFilePath());
                    } catch (IOException e) {
                        // Log error but continue with document deletion
                        System.err.println("Failed to delete file from Dropbox: " + e.getMessage());
                    }
                } else {
                    // Local file system
                    Files.deleteIfExists(Paths.get(doc.getEncryptedFilePath()));
                }
                
                // Delete document (cascade will handle keywords and search logs)
                documentRepository.delete(doc);
            } else {
                throw new SecurityException("User not authorized to delete this document");
            }
        }
    }

    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    private boolean isTextFile(String mimeType, String fileName) {
        if (mimeType == null) {
            // Check by file extension
            String extension = "";
            int lastDot = fileName.lastIndexOf('.');
            if (lastDot > 0) {
                extension = fileName.substring(lastDot + 1).toLowerCase();
            }
            return extension.matches("txt|doc|docx|pdf|html|htm|xml|json|csv|log|md|rtf");
        }
        
        return mimeType.startsWith("text/") || 
               mimeType.contains("json") || 
               mimeType.contains("xml") ||
               mimeType.contains("html") ||
               mimeType.equals("application/pdf") ||
               mimeType.contains("document") ||
               mimeType.contains("rtf");
    }

    /**
     * Extract keywords from filename
     * Handles filenames with underscores, hyphens, or camelCase
     */
    private List<String> extractKeywordsFromFilename(String fileName) {
        List<String> keywords = new ArrayList<>();
        
        if (fileName == null || fileName.isEmpty()) {
            return keywords;
        }
        
        // Remove file extension
        int lastDot = fileName.lastIndexOf('.');
        String nameWithoutExt = lastDot > 0 ? fileName.substring(0, lastDot) : fileName;
        
        // Split by common separators: underscore, hyphen, space, camelCase
        String[] parts = nameWithoutExt
                .replaceAll("_", " ")
                .replaceAll("-", " ")
                .replaceAll("(?<!^)(?=[A-Z])", " ") // Split camelCase
                .toLowerCase()
                .split("\\s+");
        
        // Common stop words that should be filtered from filenames
        Set<String> stopWords = Set.of(
            "img", "image", "photo", "pic", "picture", "file", 
            "doc", "document", "new", "copy", "final", "final2", "test", "tmp",
            "the", "a", "an", "and", "or", "but", "in", "on", "at", 
            "to", "for", "of", "with", "by", "is", "are", "was", "were", 
            "be", "been", "from", "as", "this", "that"
        );
        
        for (String part : parts) {
            part = part.trim();
            // Only add meaningful keywords (length >= 2, not just numbers, not in stop words)
            if (part.length() >= 2 && 
                !part.matches("^\\d+$") && 
                !stopWords.contains(part)) {
                keywords.add(part);
            }
        }
        
        return keywords;
    }
}
