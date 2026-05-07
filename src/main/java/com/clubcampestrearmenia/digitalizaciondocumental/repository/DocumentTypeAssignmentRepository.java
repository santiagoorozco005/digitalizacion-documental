package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.DocumentTypeAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentTypeAssignmentRepository extends JpaRepository<DocumentTypeAssignment, Long> {
    List<DocumentTypeAssignment> findByDocumentDocumentId(Long documentId);
    void deleteByDocumentDocumentId(Long documentId);
}