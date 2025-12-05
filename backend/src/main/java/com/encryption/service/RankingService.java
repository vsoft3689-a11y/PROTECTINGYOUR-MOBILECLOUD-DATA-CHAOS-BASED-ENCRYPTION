package com.encryption.service;

import com.encryption.entity.Document;
import com.encryption.entity.DocumentKeyword;
import com.encryption.entity.Keyword;
import com.encryption.entity.RankingIndex;
import com.encryption.repository.RankingIndexRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RankingService {

    private final RankingIndexRepository rankingIndexRepository;
    private final LSHService lshService;

    public RankingService(RankingIndexRepository rankingIndexRepository, LSHService lshService) {
        this.rankingIndexRepository = rankingIndexRepository;
        this.lshService = lshService;
    }

    /**
     * Calculate relevance score for a document based on keyword matches
     */
    public double calculateRelevanceScore(Document document, List<String> searchKeywords) {
        if (searchKeywords == null || searchKeywords.isEmpty()) {
            return 0.0;
        }

        double totalScore = 0.0;
        int matchCount = 0;

        // Get document keywords
        List<DocumentKeyword> docKeywords = document.getKeywords();
        if (docKeywords == null || docKeywords.isEmpty()) {
            return 0.0;
        }

        Map<String, DocumentKeyword> keywordMap = docKeywords.stream()
                .collect(Collectors.toMap(
                        dk -> dk.getKeyword().getWord().toLowerCase(),
                        dk -> dk,
                        (existing, replacement) -> existing
                ));

        // Calculate score for each search keyword
        for (String searchKeyword : searchKeywords) {
            String searchLower = searchKeyword.toLowerCase();
            
            // Exact match
            if (keywordMap.containsKey(searchLower)) {
                DocumentKeyword docKeyword = keywordMap.get(searchLower);
                totalScore += docKeyword.getFrequency() * 1.0;
                matchCount++;
            } else {
                // Fuzzy match - find similar keywords
                double maxSimilarity = 0.0;
                int maxFrequency = 0;
                
                for (Map.Entry<String, DocumentKeyword> entry : keywordMap.entrySet()) {
                    double similarity = lshService.calculateSimilarity(searchKeyword, entry.getKey());
                    if (similarity > 0.6) { // Threshold for fuzzy match
                        maxSimilarity = Math.max(maxSimilarity, similarity);
                        maxFrequency = Math.max(maxFrequency, entry.getValue().getFrequency());
                    }
                }
                
                if (maxSimilarity > 0.6) {
                    totalScore += maxFrequency * maxSimilarity * 0.8; // Fuzzy match penalty
                    matchCount++;
                }
            }
        }

        // Normalize by number of search keywords and document size
        if (matchCount == 0) {
            return 0.0;
        }

        double keywordScore = totalScore / searchKeywords.size();
        double matchRatio = (double) matchCount / searchKeywords.size();
        
        // Combine keyword frequency score with match ratio
        return keywordScore * matchRatio * (1 + Math.log10(document.getFileSize() / 1024.0 + 1));
    }

    /**
     * Rank documents by relevance
     */
    public List<Document> rankDocuments(List<Document> documents, List<String> searchKeywords) {
        Map<Document, Double> documentScores = new HashMap<>();
        
        for (Document document : documents) {
            double score = calculateRelevanceScore(document, searchKeywords);
            documentScores.put(document, score);
        }
        
        // Sort by score descending
        return documentScores.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Build ranking index for a document
     */
    public void buildRankingIndex(Document document, List<Keyword> keywords, java.util.Map<Long, Integer> keywordFrequencyMap) {
        if (keywords == null || keywords.isEmpty()) {
            return;
        }
        
        List<RankingIndex> indices = new ArrayList<>();
        
        for (Keyword keyword : keywords) {
            RankingIndex index = new RankingIndex();
            index.setDocument(document);
            index.setKeywordHash(keyword.getLshHash());
            
            // Calculate base rank score from frequency map
            Integer frequency = keywordFrequencyMap != null ? keywordFrequencyMap.get(keyword.getId()) : null;
            double rankScore = frequency != null ? frequency * 1.0 : 0.5;
            
            index.setRankScore(rankScore);
            indices.add(index);
        }
        
        if (!indices.isEmpty()) {
            rankingIndexRepository.saveAll(indices);
        }
    }
    
    /**
     * Build ranking index for a document (backward compatibility)
     */
    public void buildRankingIndex(Document document, List<Keyword> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return;
        }
        
        // Create frequency map from document keywords if available
        java.util.Map<Long, Integer> frequencyMap = new java.util.HashMap<>();
        List<DocumentKeyword> docKeywords = document.getKeywords();
        if (docKeywords != null && !docKeywords.isEmpty()) {
            for (DocumentKeyword dk : docKeywords) {
                frequencyMap.put(dk.getKeyword().getId(), dk.getFrequency());
            }
        }
        
        buildRankingIndex(document, keywords, frequencyMap);
    }

    /**
     * Get top ranked documents for keyword hashes
     */
    public List<Document> getTopRankedDocuments(List<String> keywordHashes, int limit) {
        List<RankingIndex> indices = rankingIndexRepository
                .findByKeywordHashesOrderedByRank(keywordHashes);
        
        Map<Document, Double> documentScores = new HashMap<>();
        
        for (RankingIndex index : indices) {
            Document doc = index.getDocument();
            documentScores.merge(doc, index.getRankScore(), Double::sum);
        }
        
        return documentScores.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
