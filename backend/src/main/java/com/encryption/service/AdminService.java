package com.encryption.service;

import com.encryption.entity.*;
import com.encryption.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final KeywordRepository keywordRepository;
    private final SearchLogRepository searchLogRepository;

    public AdminService(UserRepository userRepository,
                       DocumentRepository documentRepository,
                       KeywordRepository keywordRepository,
                       SearchLogRepository searchLogRepository) {
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        this.keywordRepository = keywordRepository;
        this.searchLogRepository = searchLogRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    public List<Keyword> getTopSearchedKeywords(int limit) {
        List<Keyword> allKeywords = keywordRepository.findAll();
        return allKeywords.stream()
                .sorted((k1, k2) -> Integer.compare(k2.getSearchCount(), k1.getSearchCount()))
                .limit(limit)
                .toList();
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long totalDocuments = documentRepository.count();
        long totalKeywords = keywordRepository.count();
        long totalSearches = searchLogRepository.count();
        
        // Calculate average response time
        List<SearchLog> logs = searchLogRepository.findAll();
        double avgResponseTime = 0.0;
        if (logs != null && !logs.isEmpty()) {
            avgResponseTime = logs.stream()
                    .filter(log -> log != null && log.getResponseTime() != null)
                    .mapToLong(SearchLog::getResponseTime)
                    .average()
                    .orElse(0.0);
        }
        
        stats.put("totalUsers", totalUsers);
        stats.put("totalDocuments", totalDocuments);
        stats.put("totalKeywords", totalKeywords);
        stats.put("totalSearches", totalSearches);
        stats.put("averageResponseTime", avgResponseTime);
        
        return stats;
    }

    public List<SearchLog> getAllSearchLogs() {
        return searchLogRepository.findAll();
    }
}
