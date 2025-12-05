package com.encryption.controller;

import com.encryption.entity.AccessRequest;
import com.encryption.entity.User;
import com.encryption.repository.UserRepository;
import com.encryption.service.AccessRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/access-requests")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AccessRequestController {

    private final AccessRequestService accessRequestService;
    private final UserRepository userRepository;

    public AccessRequestController(AccessRequestService accessRequestService,
                                  UserRepository userRepository) {
        this.accessRequestService = accessRequestService;
        this.userRepository = userRepository;
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestAccess(@RequestBody Map<String, Object> requestBody,
                                          Authentication authentication) {
        try {
            User requester = getCurrentUser(authentication);
            Long documentId = Long.valueOf(requestBody.get("documentId").toString());
            String message = requestBody.get("message") != null ? requestBody.get("message").toString() : null;
            
            AccessRequest request = accessRequestService.requestAccess(documentId, requester, message);
            return ResponseEntity.ok(convertToDTO(request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Request failed: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveRequest(@PathVariable Long id, Authentication authentication) {
        try {
            User owner = getCurrentUser(authentication);
            AccessRequest request = accessRequestService.approveRequest(id, owner);
            return ResponseEntity.ok(convertToDTO(request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Approval failed: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long id, Authentication authentication) {
        try {
            User owner = getCurrentUser(authentication);
            AccessRequest request = accessRequestService.rejectRequest(id, owner);
            return ResponseEntity.ok(convertToDTO(request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Rejection failed: " + e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Map<String, Object>>> getPendingRequests(Authentication authentication) {
        User owner = getCurrentUser(authentication);
        List<AccessRequest> requests = accessRequestService.getPendingRequestsForOwner(owner);
        List<Map<String, Object>> dtos = requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/my-requests")
    public ResponseEntity<List<Map<String, Object>>> getMyRequests(Authentication authentication) {
        User requester = getCurrentUser(authentication);
        List<AccessRequest> requests = accessRequestService.getRequestsByRequester(requester);
        List<Map<String, Object>> dtos = requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Map<String, Object> convertToDTO(AccessRequest request) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", request.getId());
        dto.put("documentId", request.getDocument().getId());
        dto.put("documentName", request.getDocument().getFileName());
        dto.put("requesterId", request.getRequester().getId());
        dto.put("requesterUsername", request.getRequester().getUsername());
        dto.put("ownerId", request.getOwner().getId());
        dto.put("ownerUsername", request.getOwner().getUsername());
        dto.put("status", request.getStatus().name());
        dto.put("message", request.getMessage());
        dto.put("requestedAt", request.getRequestedAt());
        dto.put("respondedAt", request.getRespondedAt());
        return dto;
    }
}

