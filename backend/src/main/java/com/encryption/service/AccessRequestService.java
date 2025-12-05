package com.encryption.service;

import com.encryption.entity.AccessRequest;
import com.encryption.entity.Document;
import com.encryption.entity.User;
import com.encryption.repository.AccessRequestRepository;
import com.encryption.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AccessRequestService {

    private final AccessRequestRepository accessRequestRepository;
    private final DocumentRepository documentRepository;

    public AccessRequestService(AccessRequestRepository accessRequestRepository,
                               DocumentRepository documentRepository) {
        this.accessRequestRepository = accessRequestRepository;
        this.documentRepository = documentRepository;
    }

    public AccessRequest requestAccess(Long documentId, User requester, String message) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Check if already requested
        if (accessRequestRepository.existsByDocumentAndRequesterAndStatus(
                document, requester, AccessRequest.Status.PENDING)) {
            throw new RuntimeException("You already have a pending request for this document");
        }

        // Check if already approved
        if (accessRequestRepository.existsByDocumentAndRequesterAndStatus(
                document, requester, AccessRequest.Status.APPROVED)) {
            throw new RuntimeException("You already have access to this document");
        }

        // Cannot request access to own document
        if (document.getUser().getId().equals(requester.getId())) {
            throw new RuntimeException("You cannot request access to your own document");
        }

        AccessRequest request = new AccessRequest();
        request.setDocument(document);
        request.setRequester(requester);
        request.setOwner(document.getUser());
        request.setStatus(AccessRequest.Status.PENDING);
        request.setMessage(message);
        request.setRequestedAt(LocalDateTime.now());

        return accessRequestRepository.save(request);
    }

    public AccessRequest approveRequest(Long requestId, User owner) {
        AccessRequest request = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("You are not authorized to approve this request");
        }

        if (request.getStatus() != AccessRequest.Status.PENDING) {
            throw new RuntimeException("Request is already processed");
        }

        request.setStatus(AccessRequest.Status.APPROVED);
        request.setRespondedAt(LocalDateTime.now());

        return accessRequestRepository.save(request);
    }

    public AccessRequest rejectRequest(Long requestId, User owner) {
        AccessRequest request = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("You are not authorized to reject this request");
        }

        if (request.getStatus() != AccessRequest.Status.PENDING) {
            throw new RuntimeException("Request is already processed");
        }

        request.setStatus(AccessRequest.Status.REJECTED);
        request.setRespondedAt(LocalDateTime.now());

        return accessRequestRepository.save(request);
    }

    public List<AccessRequest> getPendingRequestsForOwner(User owner) {
        return accessRequestRepository.findByOwnerAndStatus(owner, AccessRequest.Status.PENDING);
    }

    public List<AccessRequest> getRequestsByRequester(User requester) {
        return accessRequestRepository.findByRequester(requester);
    }

    public boolean hasAccess(Long documentId, User user) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Owner always has access
        if (document.getUser().getId().equals(user.getId())) {
            return true;
        }

        // Check if user has approved request
        Optional<AccessRequest> request = accessRequestRepository.findByDocumentAndRequesterAndStatus(
                document, user, AccessRequest.Status.APPROVED);

        return request.isPresent();
    }
}

