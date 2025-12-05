package com.encryption.controller;

import com.encryption.dto.DocumentDTO;
import com.encryption.entity.Document;
import com.encryption.entity.User;
import com.encryption.repository.UserRepository;
import com.encryption.service.DocumentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DocumentController {

    private final DocumentService documentService;
    private final UserRepository userRepository;
    private final com.encryption.service.AccessRequestService accessRequestService;

    public DocumentController(DocumentService documentService, UserRepository userRepository,
                             com.encryption.service.AccessRequestService accessRequestService) {
        this.documentService = documentService;
        this.userRepository = userRepository;
        this.accessRequestService = accessRequestService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file,
                                           @RequestParam(value = "keywords", required = false) String keywords,
                                           Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Document document = documentService.uploadDocument(file, user, keywords);
            return ResponseEntity.ok(convertToDTO(document));
        } catch (Exception e) {
            // Log the full exception for debugging
            e.printStackTrace();
            // Get the root cause message
            Throwable cause = e;
            while (cause.getCause() != null && cause.getCause() != cause) {
                cause = cause.getCause();
            }
            String errorMessage = cause.getMessage() != null ? cause.getMessage() : e.getClass().getSimpleName();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Upload failed: " + errorMessage);
        }
    }

    @GetMapping
    public ResponseEntity<List<DocumentDTO>> getMyDocuments(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<Document> documents = documentService.getUserDocuments(user.getId());
        List<DocumentDTO> dtos = documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/all")
    public ResponseEntity<List<DocumentDTO>> getAllDocuments(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<Document> documents = documentService.getAllDocuments();
        List<DocumentDTO> dtos = documents.stream()
                .filter(doc -> !doc.getUser().getId().equals(user.getId())) // Exclude own documents
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDocument(@PathVariable Long id, Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Document document = documentService.getDocument(id, null)
                    .orElseThrow(() -> new RuntimeException("Document not found"));
            
            // Check if user is owner or has approved access
            boolean isOwner = document.getUser().getId().equals(user.getId());
            
            if (!isOwner) {
                // Not owner - check if has approved access
                boolean hasAccess = accessRequestService.hasAccess(id, user);
                
                if (!hasAccess) {
                    // No access - automatically create access request
                    try {
                        accessRequestService.requestAccess(id, user, 
                            "Automatic access request from download attempt");
                    } catch (Exception e) {
                        // Request might already exist, that's okay
                    }
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied. An access request has been sent to the document owner. Please wait for approval.");
                }
            }

            byte[] fileContent = documentService.decryptDocument(document);

            HttpHeaders headers = new HttpHeaders();
            // Ensure proper content type for binary files
            String contentType = document.getMimeType();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "application/octet-stream";
            }
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentDispositionFormData("attachment", document.getFileName());
            headers.setContentLength(fileContent.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);
        } catch (Exception e) {
            e.printStackTrace(); // Log full stack trace
            String errorMessage = e.getMessage();
            // Get root cause
            Throwable cause = e;
            while (cause.getCause() != null && cause.getCause() != cause) {
                cause = cause.getCause();
            }
            errorMessage = cause.getMessage() != null ? cause.getMessage() : errorMessage;
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Download failed: " + errorMessage);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocument(@PathVariable Long id, Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            documentService.deleteDocument(id, user.getId());
            return ResponseEntity.ok().body("Document deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Delete failed: " + e.getMessage());
        }
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private DocumentDTO convertToDTO(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.setId(document.getId());
        dto.setFileName(document.getFileName());
        dto.setFileSize(document.getFileSize());
        dto.setMimeType(document.getMimeType());
        dto.setUploadedAt(document.getUploadedAt());
        dto.setUserId(document.getUser().getId());
        dto.setUsername(document.getUser().getUsername());
        dto.setManualKeywords(document.getManualKeywords());
        return dto;
    }
}
