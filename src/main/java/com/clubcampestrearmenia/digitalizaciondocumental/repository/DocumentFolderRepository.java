package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.DocumentFolder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentFolderRepository extends JpaRepository<DocumentFolder, Long> {

    // Contar documentos en una carpeta
    Long countByFolderFolderId(Long folderId);

    // Obtener documentos de una carpeta
    List<DocumentFolder> findByFolderFolderId(Long folderId);

    // Obtener carpetas de un documento
    List<DocumentFolder> findByDocumentDocumentId(Long documentId);

    // Eliminar asignaciones de un documento
    void deleteByDocumentDocumentId(Long documentId);
}