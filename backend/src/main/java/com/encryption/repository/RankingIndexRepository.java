package com.encryption.repository;

import com.encryption.entity.RankingIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RankingIndexRepository extends JpaRepository<RankingIndex, Long> {
    List<RankingIndex> findByKeywordHash(String keywordHash);
    List<RankingIndex> findByKeywordHashIn(List<String> keywordHashes);
    
    @Query("SELECT r FROM RankingIndex r WHERE r.keywordHash IN :keywordHashes ORDER BY r.rankScore DESC")
    List<RankingIndex> findByKeywordHashesOrderedByRank(List<String> keywordHashes);
    
    List<RankingIndex> findByDocumentId(Long documentId);
    
    void deleteByDocumentId(Long documentId);
}
