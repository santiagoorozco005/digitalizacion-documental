package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentAssignFoldersRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentUploadRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.HideDocumentRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentDetailResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.MessageResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.DocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("DocumentController is alive! ");
    }


// Subir documento
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDetailResponse> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentTitle") String documentTitle,
            @RequestParam("year") Integer year,
            @RequestParam("areaId") Long areaId,
            @RequestParam(value = "documentTypeIds", required = false) String documentTypeIds,
            @RequestParam(value = "folderIds", required = false) String folderIds,
            Authentication authentication) {

        // Convertir strings a listas
        List<Long> documentTypeIdsList = documentTypeIds != null && !documentTypeIds.isEmpty()
                ? Arrays.stream(documentTypeIds.split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .collect(Collectors.toList())
                : List.of();

        List<Long> folderIdsList = folderIds != null && !folderIds.isEmpty()
                ? Arrays.stream(folderIds.split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .collect(Collectors.toList())
                : List.of();

        // Construir el request
        DocumentUploadRequest request = new DocumentUploadRequest();
        request.setDocumentTitle(documentTitle);
        request.setYear(year);
        request.setAreaId(areaId);
        request.setDocumentTypeIds(documentTypeIdsList);
        request.setFolderIds(folderIdsList);

        DocumentDetailResponse response = documentService.uploadDocument(file, request, authentication.getName());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Obtener documento por ID
    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentDetailResponse> getDocumentById(@PathVariable Long documentId) {
        DocumentDetailResponse document = documentService.getDocumentById(documentId);
        return ResponseEntity.ok(document);
    }

    // Listar documentos de una carpeta
    @GetMapping("/folder/{folderId}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByFolder(@PathVariable Long folderId) {
        List<DocumentResponse> documents = documentService.getDocumentsByFolder(folderId);
        return ResponseEntity.ok(documents);
    }

    // Listar documentos de un área
    @GetMapping("/area/{areaId}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByArea(@PathVariable Long areaId) {
        List<DocumentResponse> documents = documentService.getDocumentsByArea(areaId);
        return ResponseEntity.ok(documents);
    }

    // Buscar por título
    @GetMapping("/search/title")
    public ResponseEntity<List<DocumentResponse>> searchByTitle(@RequestParam String keyword) {
        List<DocumentResponse> documents = documentService.searchDocumentsByTitle(keyword);
        return ResponseEntity.ok(documents);
    }

    // Buscar por año
    @GetMapping("/search/year/{year}")
    public ResponseEntity<List<DocumentResponse>> searchByYear(@PathVariable Integer year) {
        List<DocumentResponse> documents = documentService.getDocumentsByYear(year);
        return ResponseEntity.ok(documents);
    }

    // Búsqueda avanzada
    @GetMapping("/search")
    public ResponseEntity<List<DocumentResponse>> searchDocuments(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long docTypeId,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {

        List<DocumentResponse> documents = documentService.searchDocumentsForUser(
                authentication.getName(),
                areaId,
                year,
                docTypeId,
                keyword
        );

        return ResponseEntity.ok(documents);
    }

    // Descargar documento
    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long documentId) {
        Resource resource = documentService.downloadDocument(documentId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // Actualizar metadatos
    @PutMapping("/{documentId}")
    public ResponseEntity<DocumentDetailResponse> updateDocument(
            @PathVariable Long documentId,
            @Valid @RequestBody DocumentUpdateRequest request) {

        DocumentDetailResponse response = documentService.updateDocument(documentId, request);
        return ResponseEntity.ok(response);
    }

    // Reasignar carpetas
    @PatchMapping("/{documentId}/folders")
    public ResponseEntity<DocumentDetailResponse> assignFolders(
            @PathVariable Long documentId,
            @Valid @RequestBody DocumentAssignFoldersRequest request,
            Authentication authentication) {

        DocumentDetailResponse response = documentService.assignFolders(documentId, request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    // Activar/Desactivar documento
    @PatchMapping("/{documentId}/toggle-status")
    public ResponseEntity<DocumentDetailResponse> toggleDocumentStatus(@PathVariable Long documentId) {
        DocumentDetailResponse response = documentService.toggleDocumentStatus(documentId);
        return ResponseEntity.ok(response);
    }

    // Eliminar documento (soft delete)
    @DeleteMapping("/{documentId}")
    public ResponseEntity<MessageResponse> deleteDocument(@PathVariable Long documentId) {
        documentService.deleteDocument(documentId);
        return ResponseEntity.ok(new MessageResponse("Documento desactivado exitosamente"));
    }

    // Ocultar documento temporalmente
    @PatchMapping("/{documentId}/hide")
    public ResponseEntity<DocumentDetailResponse> hideDocument(
            @PathVariable Long documentId,
            @Valid @RequestBody HideDocumentRequest request,
            Authentication authentication) {

        DocumentDetailResponse response = documentService.hideDocument(
                documentId, request, authentication.getName()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{documentId}/unhide")
    public ResponseEntity<DocumentDetailResponse> unhideDocument(@PathVariable Long documentId) {
        DocumentDetailResponse response = documentService.unhideDocument(documentId);
        return ResponseEntity.ok(response);
    }

    // Obtener documentos ocultos de una carpeta
    @GetMapping("/folder/{folderId}/hidden")
    public ResponseEntity<List<DocumentResponse>> getHiddenDocuments(@PathVariable Long folderId) {
        List<DocumentResponse> documents = documentService.getHiddenDocuments(folderId);
        return ResponseEntity.ok(documents);
    }
}
