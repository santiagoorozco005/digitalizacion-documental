package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByAreaAreaIdAndIsActiveTrue(Long areaId);

    List<Document> findByYearAndIsActiveTrue(Integer year);

    @Query("SELECT d FROM Document d WHERE d.documentTitle LIKE %:keyword% AND d.isActive = true")
    List<Document> searchByTitle(@Param("keyword") String keyword);

    List<Document> findByFileHash(String fileHash);

    // NUEVO - Para contar documentos por área
    Long countByAreaAndIsActiveTrue(Area area);
}