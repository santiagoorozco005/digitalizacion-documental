package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentAssignFoldersRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentUploadRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.HideDocumentRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentDetailResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {

    // Subir documento
    DocumentDetailResponse uploadDocument(MultipartFile file, DocumentUploadRequest request, String username);

    // Obtener documento por ID
    DocumentDetailResponse getDocumentById(Long documentId);

    // Listar documentos de una carpeta
    List<DocumentResponse> getDocumentsByFolder(Long folderId);

    // Listar documentos de un área
    List<DocumentResponse> getDocumentsByArea(Long areaId);

    // Buscar documentos por título
    List<DocumentResponse> searchDocumentsByTitle(String keyword);

    // Buscar documentos por año
    List<DocumentResponse> getDocumentsByYear(Integer year);

    // Buscar documentos por múltiples criterios
    List<DocumentResponse> searchDocuments(Long areaId, Integer year, Long docTypeId, String keyword);

    // Descargar documento
    Resource downloadDocument(Long documentId);

    // Actualizar metadatos
    DocumentDetailResponse updateDocument(Long documentId, DocumentUpdateRequest request);

    // Reasignar carpetas
    DocumentDetailResponse assignFolders(Long documentId, DocumentAssignFoldersRequest request, String username);

    // Activar/Desactivar documento
    DocumentDetailResponse toggleDocumentStatus(Long documentId);

    // Eliminar documento (soft delete)
    void deleteDocument(Long documentId);

    DocumentDetailResponse hideDocument(Long documentId, HideDocumentRequest request, String username);

    DocumentDetailResponse unhideDocument(Long documentId);

    List<DocumentResponse> getHiddenDocuments(Long folderId);

    List<DocumentResponse> searchDocumentsForUser(
            String username,
            Long areaId,
            Integer year,
            Long docTypeId,
            String keyword
    );
}