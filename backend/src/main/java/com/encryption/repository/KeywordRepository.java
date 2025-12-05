package com.encryption.repository;

import com.encryption.entity.Keyword;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, Long> {
    Optional<Keyword> findByWord(String word);
    List<Keyword> findByLshHashIn(List<String> lshHashes);
    
    @Query("SELECT k FROM Keyword k ORDER BY k.searchCount DESC")
    List<Keyword> findTopSearchedKeywords(Pageable pageable);
}
