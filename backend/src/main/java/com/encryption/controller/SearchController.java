package com.encryption.controller;

import com.encryption.dto.DocumentDTO;
import com.encryption.dto.SearchRequest;
import com.encryption.entity.Document;
import com.encryption.entity.User;
import com.encryption.repository.UserRepository;
import com.encryption.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class SearchController {

    private final SearchService searchService;
    private final UserRepository userRepository;

    public SearchController(SearchService searchService, UserRepository userRepository) {
        this.searchService = searchService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<List<DocumentDTO>> search(@RequestBody SearchRequest request,
                                                    Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<Document> documents = searchService.fuzzySearch(request.getQuery(), user);
        
        List<DocumentDTO> dtos = documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(dtos);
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
