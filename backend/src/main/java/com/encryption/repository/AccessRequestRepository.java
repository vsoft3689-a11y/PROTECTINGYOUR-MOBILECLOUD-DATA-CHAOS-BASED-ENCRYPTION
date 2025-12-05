package com.encryption.repository;

import com.encryption.entity.AccessRequest;
import com.encryption.entity.Document;
import com.encryption.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {
    List<AccessRequest> findByDocumentAndStatus(Document document, AccessRequest.Status status);
    List<AccessRequest> findByOwnerAndStatus(User owner, AccessRequest.Status status);
    List<AccessRequest> findByRequester(User requester);
    Optional<AccessRequest> findByDocumentAndRequesterAndStatus(Document document, User requester, AccessRequest.Status status);
    boolean existsByDocumentAndRequesterAndStatus(Document document, User requester, AccessRequest.Status status);
}

