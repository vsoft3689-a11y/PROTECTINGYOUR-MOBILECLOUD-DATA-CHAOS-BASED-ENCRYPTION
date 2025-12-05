package com.encryption.repository;

import com.encryption.entity.DocumentKeyword;
import com.encryption.entity.Keyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentKeywordRepository extends JpaRepository<DocumentKeyword, Long> {
    List<DocumentKeyword> findByKeyword(Keyword keyword);
    List<DocumentKeyword> findByKeywordIn(List<Keyword> keywords);
}
