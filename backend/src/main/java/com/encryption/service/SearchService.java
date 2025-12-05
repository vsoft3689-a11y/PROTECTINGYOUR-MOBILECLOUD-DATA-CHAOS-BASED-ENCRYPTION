package com.encryption.service;

import com.encryption.entity.*;
import com.encryption.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SearchService {

    private final KeywordRepository keywordRepository;
    private final DocumentKeywordRepository documentKeywordRepository;
    private final DocumentRepository documentRepository;
    private final SearchLogRepository searchLogRepository;
    private final RankingIndexRepository rankingIndexRepository;
    private final LSHService lshService;
    private final RankingService rankingService;
    private final ChaosEncryptionService encryptionService;

    public SearchService(KeywordRepository keywordRepository,
                        DocumentKeywordRepository documentKeywordRepository,
                        DocumentRepository documentRepository,
                        SearchLogRepository searchLogRepository,
                        RankingIndexRepository rankingIndexRepository,
                        LSHService lshService,
                        RankingService rankingService,
                        ChaosEncryptionService encryptionService) {
        this.keywordRepository = keywordRepository;
        this.documentKeywordRepository = documentKeywordRepository;
        this.documentRepository = documentRepository;
        this.searchLogRepository = searchLogRepository;
        this.rankingIndexRepository = rankingIndexRepository;
        this.lshService = lshService;
        this.rankingService = rankingService;
        this.encryptionService = encryptionService;
    }

    public List<Document> fuzzySearch(String query, User user) {
        long startTime = System.currentTimeMillis();
        
        // Hash the search query for privacy (not stored in plain text)
        String queryHash = encryptionService.hashString(query);
        
        // Extract keywords from search query
        List<String> searchKeywords = lshService.extractKeywords(query);
        
        // Generate LSH hashes for fuzzy matching
        Set<String> allLSHHashes = new HashSet<>();
        for (String keyword : searchKeywords) {
            allLSHHashes.addAll(lshService.generateLSHHashes(keyword));
        }
        
        // Find matching keywords using LSH hashes (keyword-based search - PRIORITY)
        List<Keyword> matchingKeywords = keywordRepository.findByLshHashIn(new ArrayList<>(allLSHHashes));
        
        // Find documents containing these keywords
        Set<Document> matchingDocuments = new HashSet<>();
        if (!matchingKeywords.isEmpty()) {
            List<DocumentKeyword> docKeywords = documentKeywordRepository.findByKeywordIn(matchingKeywords);
            for (DocumentKeyword dk : docKeywords) {
                matchingDocuments.add(dk.getDocument());
            }
        }
        
        // Also check manual keywords for exact matches (higher priority)
        // Search ALL documents, not just user's documents
        String queryLower = query.toLowerCase();
        List<Document> allDocs = documentRepository.findAll();
        for (Document doc : allDocs) {
            if (doc.getManualKeywords() != null && !doc.getManualKeywords().isEmpty()) {
                String[] manualKeywords = doc.getManualKeywords().split(",");
                for (String keyword : manualKeywords) {
                    if (keyword.trim().toLowerCase().contains(queryLower)) {
                        matchingDocuments.add(doc);
                        break;
                    }
                }
            }
        }
        
        // Don't filter - return all matching documents (both own and others)
        // This allows users to search and find documents from other users
        List<Document> allMatchingDocuments = new ArrayList<>(matchingDocuments);
        
        // Rank documents by relevance (manual keywords weighted higher)
        List<Document> rankedDocuments = rankingService.rankDocuments(allMatchingDocuments, searchKeywords);
        
        // Log search (only hash, not actual query)
        long responseTime = System.currentTimeMillis() - startTime;
        logSearch(user, rankedDocuments, queryHash, responseTime);
        
        // Update keyword search counts
        for (Keyword keyword : matchingKeywords) {
            keyword.setSearchCount(keyword.getSearchCount() + 1);
            keywordRepository.save(keyword);
        }
        
        return rankedDocuments;
    }

    private void logSearch(User user, List<Document> documents, String queryHash, long responseTime) {
        for (Document document : documents) {
            SearchLog log = new SearchLog();
            log.setUser(user);
            log.setDocument(document);
            log.setSearchQueryHash(queryHash);
            log.setResponseTime(responseTime);
            log.setSearchedAt(LocalDateTime.now());
            searchLogRepository.save(log);
        }
    }

    public List<Document> searchByKeywordHashes(List<String> keywordHashes, int limit) {
        List<RankingIndex> indices = rankingIndexRepository
                .findByKeywordHashesOrderedByRank(keywordHashes);
        
        Map<Document, Double> documentScores = new HashMap<>();
        for (RankingIndex index : indices) {
            documentScores.merge(index.getDocument(), index.getRankScore(), Double::sum);
        }
        
        return documentScores.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
