package com.encryption.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Service
public class LSHService {

    private static final int SHINGLE_SIZE = 3;
    private static final int NUM_HASHES = 5;
    private static final int BAND_SIZE = 2;

    /**
     * Creates shingles (n-grams) from a word
     */
    public Set<String> createShingles(String word) {
        Set<String> shingles = new HashSet<>();
        if (word == null || word.length() < SHINGLE_SIZE) {
            shingles.add(word);
            return shingles;
        }
        
        word = word.toLowerCase();
        for (int i = 0; i <= word.length() - SHINGLE_SIZE; i++) {
            shingles.add(word.substring(i, i + SHINGLE_SIZE));
        }
        return shingles;
    }

    /**
     * Generates LSH hash for fuzzy matching
     */
    public String generateLSHHash(String word) {
        Set<String> shingles = createShingles(word);
        List<Integer> minHashes = new ArrayList<>();
        
        // Generate multiple hash values and take minimum (MinHash)
        for (int i = 0; i < NUM_HASHES; i++) {
            int minHash = Integer.MAX_VALUE;
            for (String shingle : shingles) {
                int hash = hashShingle(shingle, i);
                minHash = Math.min(minHash, hash);
            }
            minHashes.add(minHash);
        }
        
        // Create bands for locality-sensitive hashing
        List<String> bands = new ArrayList<>();
        for (int i = 0; i < minHashes.size(); i += BAND_SIZE) {
            StringBuilder band = new StringBuilder();
            for (int j = i; j < Math.min(i + BAND_SIZE, minHashes.size()); j++) {
                band.append(minHashes.get(j)).append(":");
            }
            bands.add(band.toString());
        }
        
        // Hash the bands
        String combined = String.join("|", bands);
        return hashString(combined);
    }

    /**
     * Generates multiple LSH hashes for fuzzy matching (to catch variations)
     */
    public List<String> generateLSHHashes(String word) {
        List<String> hashes = new ArrayList<>();
        hashes.add(generateLSHHash(word));
        
        // Generate variations for fuzzy matching
        if (word.length() > 1) {
            // Remove one character variations
            for (int i = 0; i < word.length(); i++) {
                String variation = word.substring(0, i) + word.substring(i + 1);
                hashes.add(generateLSHHash(variation));
            }
        }
        
        return hashes;
    }

    /**
     * Hash a shingle with a seed
     */
    private int hashShingle(String shingle, int seed) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            digest.update((shingle + seed).getBytes(StandardCharsets.UTF_8));
            byte[] hash = digest.digest();
            return Math.abs(new String(hash).hashCode());
        } catch (Exception e) {
            return shingle.hashCode() + seed;
        }
    }

    /**
     * Hash a string
     */
    private String hashString(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash).substring(0, 32);
        } catch (Exception e) {
            return Integer.toString(input.hashCode());
        }
    }

    /**
     * Calculate similarity between two words using Jaccard similarity
     */
    public double calculateSimilarity(String word1, String word2) {
        Set<String> shingles1 = createShingles(word1.toLowerCase());
        Set<String> shingles2 = createShingles(word2.toLowerCase());
        
        Set<String> intersection = new HashSet<>(shingles1);
        intersection.retainAll(shingles2);
        
        Set<String> union = new HashSet<>(shingles1);
        union.addAll(shingles2);
        
        if (union.isEmpty()) return 0.0;
        return (double) intersection.size() / union.size();
    }

    /**
     * Extract keywords from text content
     */
    public List<String> extractKeywords(String content) {
        if (content == null || content.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Simple keyword extraction - split by non-word characters
        String[] words = content.toLowerCase().replaceAll("[^a-z0-9\\s]", " ")
                .split("\\s+");
        
        List<String> keywords = new ArrayList<>();
        Set<String> stopWords = Set.of("the", "a", "an", "and", "or", "but", "in", "on", "at", 
                "to", "for", "of", "with", "by", "is", "are", "was", "were", "be", "been");
        
        for (String word : words) {
            word = word.trim();
            if (word.length() > 2 && !stopWords.contains(word)) {
                keywords.add(word);
            }
        }
        
        return keywords;
    }
}
