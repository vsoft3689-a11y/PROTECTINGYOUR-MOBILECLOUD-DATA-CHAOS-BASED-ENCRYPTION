package com.encryption.controller;

import com.encryption.dto.DocumentDTO;
import com.encryption.dto.UserDTO;
import com.encryption.entity.Document;
import com.encryption.entity.Keyword;
import com.encryption.entity.User;
import com.encryption.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        List<UserDTO> dtos = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/documents")
    public ResponseEntity<List<DocumentDTO>> getAllDocuments() {
        List<Document> documents = adminService.getAllDocuments();
        List<DocumentDTO> dtos = documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/keywords/top")
    public ResponseEntity<List<Map<String, Object>>> getTopKeywords(@RequestParam(defaultValue = "10") int limit) {
        List<Keyword> keywords = adminService.getTopSearchedKeywords(limit);
        List<Map<String, Object>> result = keywords.stream()
                .map(k -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("word", k.getWord());
                    map.put("searchCount", k.getSearchCount());
                    return map;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        try {
            return ResponseEntity.ok(adminService.getStatistics());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to load statistics: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().toString());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setFailedLoginAttempts(user.getFailedLoginAttempts());
        return dto;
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
        return dto;
    }
}
