package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentAssignFoldersRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.DocumentUploadRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.HideDocumentRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentDetailResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.*;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.*;
import com.clubcampestrearmenia.digitalizaciondocumental.service.DocumentService;
import com.clubcampestrearmenia.digitalizaciondocumental.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;
@Service
@Transactional
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private DocumentTypeRepository documentTypeRepository;

    @Autowired
    private DocumentFolderRepository documentFolderRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Autowired
    private DocumentTypeAssignmentRepository documentTypeAssignmentRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public DocumentDetailResponse uploadDocument(MultipartFile file, DocumentUploadRequest request, String username) {
        try {
            // Validar archivo
            fileStorageService.validateFile(file);

            // Obtener entidades relacionadas
            Area area = areaRepository.findById(request.getAreaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Área", "id", request.getAreaId()));

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", username));

            // Generar hash del archivo
            String fileHash = fileStorageService.generateFileHash(file);

            // Verificar si ya existe un documento con el mismo hash
            List<Document> existingDocs = documentRepository.findByFileHash(fileHash);
            if (!existingDocs.isEmpty()) {
                throw new IllegalStateException("Este archivo ya existe en el sistema");
            }

            // Almacenar archivo físico
            String filePath = fileStorageService.storeFile(file, request.getAreaId(), request.getYear());

            // Crear documento
            Document document = new Document();
            document.setDocumentTitle(request.getDocumentTitle());
            document.setFilePath(filePath);
            document.setFileHash(fileHash);
            document.setYear(request.getYear());
            document.setArea(area);
            document.setUploadedBy(user);
            document.setFileSize(file.getSize());
            document.setIsActive(true);

            Document savedDocument = documentRepository.save(document);

            // Asignar tipos documentales
            for (Long typeId : request.getDocumentTypeIds()) {
                DocumentType docType = documentTypeRepository.findById(typeId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tipo documental", "id", typeId));

                DocumentTypeAssignment assignment = new DocumentTypeAssignment();
                assignment.setDocument(savedDocument);
                assignment.setDocumentType(docType);
                assignment.setAssignedBy(user);
                documentTypeAssignmentRepository.save(assignment);
            }

            // Asignar a carpetas
            for (Long folderId : request.getFolderIds()) {
                Folder folder = folderRepository.findById(folderId)
                        .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

                // Validar que la carpeta pertenezca a la misma área
                if (!folder.getArea().getAreaId().equals(area.getAreaId())) {
                    throw new IllegalArgumentException("La carpeta debe pertenecer a la misma área del documento");
                }

                DocumentFolder documentFolder = new DocumentFolder();
                documentFolder.setDocument(savedDocument);
                documentFolder.setFolder(folder);
                documentFolder.setAssignedBy(user);
                documentFolderRepository.save(documentFolder);
            }

            return mapToDetailResponse(savedDocument);

        } catch (IOException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al procesar el archivo: " + e.getMessage(), e);
        }
    }

    @Override
    public DocumentDetailResponse hideDocument(Long documentId, HideDocumentRequest request, String username) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        document.setHiddenUntil(request.getHiddenUntil());
        document.setHiddenBy(username);
        document.setHiddenAt(LocalDateTime.now());

        Document updatedDocument = documentRepository.save(document);
        return mapToDetailResponse(updatedDocument);
    }

    @Override
    public DocumentDetailResponse unhideDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        document.setHiddenUntil(null);
        document.setHiddenBy(null);
        document.setHiddenAt(null);

        Document updatedDocument = documentRepository.save(document);
        return mapToDetailResponse(updatedDocument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getHiddenDocuments(Long folderId) {
        List<DocumentFolder> documentFolders = documentFolderRepository.findByFolderFolderId(folderId);

        return documentFolders.stream()
                .map(df -> df.getDocument())
                .filter(doc -> doc.isCurrentlyHidden())
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> searchDocumentsForUser(
            String username,
            Long areaId,
            Integer year,
            Long docTypeId,
            String keyword) {

        // Obtener usuario
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", username));

        // Si es admin, buscar en todo
        if (user.getRole().getIsAdmin()) {
            return searchDocuments(areaId, year, docTypeId, keyword);
        }

        // Obtener áreas permitidas para el usuario
        Set<Long> allowedAreaIds = new HashSet<>();

        // 1. Área primaria del usuario
        allowedAreaIds.add(user.getPrimaryArea().getAreaId());

        // 2. Áreas con permisos adicionales activos y no expirados
        List<UserPermission> permissions = userPermissionRepository
                .findByUserUserIdAndIsActiveTrue(user.getUserId());

        permissions.stream()
                .filter(p -> p.getCanView())
                .filter(p -> p.getExpiresAt() == null || LocalDateTime.now().isBefore(p.getExpiresAt()))
                .forEach(p -> allowedAreaIds.add(p.getArea().getAreaId()));

        // Buscar documentos
        List<Document> documents = documentRepository.findAll();

        return documents.stream()
                .filter(doc -> doc.getIsActive())
                .filter(doc -> !doc.isCurrentlyHidden())
                // Filtrar solo áreas permitidas
                .filter(doc -> allowedAreaIds.contains(doc.getArea().getAreaId()))
                // Filtros de búsqueda
                .filter(doc -> areaId == null || doc.getArea().getAreaId().equals(areaId))
                .filter(doc -> year == null || doc.getYear().equals(year))
                .filter(doc -> keyword == null || keyword.isEmpty() ||
                        doc.getDocumentTitle().toLowerCase().contains(keyword.toLowerCase()))
                // Filtro por tipo de documento
                .filter(doc -> {
                    if (docTypeId == null) return true;

                    List<DocumentTypeAssignment> assignments =
                            documentTypeAssignmentRepository.findByDocumentDocumentId(doc.getDocumentId());

                    return assignments.stream()
                            .anyMatch(dta -> dta.getDocumentType().getDocTypeId().equals(docTypeId));
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDetailResponse getDocumentById(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        return mapToDetailResponse(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByFolder(Long folderId) {
        List<DocumentFolder> documentFolders = documentFolderRepository.findByFolderFolderId(folderId);

        return documentFolders.stream()
                .map(df -> df.getDocument())
                .filter(doc -> !doc.isCurrentlyHidden())  // ← AGREGAR ESTO
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByArea(Long areaId) {
        List<Document> documents = documentRepository.findByAreaAreaIdAndIsActiveTrue(areaId);

        return documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> searchDocumentsByTitle(String keyword) {
        List<Document> documents = documentRepository.searchByTitle(keyword);

        return documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByYear(Integer year) {
        List<Document> documents = documentRepository.findByYearAndIsActiveTrue(year);

        return documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> searchDocuments(Long areaId, Integer year, Long docTypeId, String keyword) {
        List<Document> documents = documentRepository.findAll();

        return documents.stream()
                .filter(doc -> doc.getIsActive())
                .filter(doc -> !doc.isCurrentlyHidden())  // ← No mostrar ocultos
                .filter(doc -> areaId == null || doc.getArea().getAreaId().equals(areaId))
                .filter(doc -> year == null || doc.getYear().equals(year))
                .filter(doc -> keyword == null || keyword.isEmpty() ||
                        doc.getDocumentTitle().toLowerCase().contains(keyword.toLowerCase()))
                // ← AGREGAR FILTRO POR TIPO DE DOCUMENTO
                .filter(doc -> {
                    if (docTypeId == null) return true;

                    List<DocumentTypeAssignment> assignments =
                            documentTypeAssignmentRepository.findByDocumentDocumentId(doc.getDocumentId());

                    return assignments.stream()
                            .anyMatch(dta -> dta.getDocumentType().getDocTypeId().equals(docTypeId));
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        return fileStorageService.loadFileAsResource(document.getFilePath());
    }

    @Override
    public DocumentDetailResponse updateDocument(Long documentId, DocumentUpdateRequest request) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        // Actualizar título
        if (request.getDocumentTitle() != null) {
            document.setDocumentTitle(request.getDocumentTitle());
        }

        // Actualizar año
        if (request.getYear() != null) {
            document.setYear(request.getYear());
        }

        // Actualizar tipos documentales
        if (request.getDocumentTypeIds() != null && !request.getDocumentTypeIds().isEmpty()) {
            // Eliminar asignaciones actuales
            documentTypeAssignmentRepository.deleteByDocumentDocumentId(documentId);

            // Crear nuevas asignaciones
            User currentUser = userRepository.findByUsername("admin").orElseThrow(); // TODO: Obtener usuario del contexto

            for (Long typeId : request.getDocumentTypeIds()) {
                DocumentType docType = documentTypeRepository.findById(typeId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tipo documental", "id", typeId));

                DocumentTypeAssignment assignment = new DocumentTypeAssignment();
                assignment.setDocument(document);
                assignment.setDocumentType(docType);
                assignment.setAssignedBy(currentUser);
                documentTypeAssignmentRepository.save(assignment);
            }
        }

        Document updatedDocument = documentRepository.save(document);
        return mapToDetailResponse(updatedDocument);
    }

    @Override
    public DocumentDetailResponse assignFolders(Long documentId, DocumentAssignFoldersRequest request, String username) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", username));

        // Eliminar asignaciones actuales
        documentFolderRepository.deleteByDocumentDocumentId(documentId);

        // Crear nuevas asignaciones
        for (Long folderId : request.getFolderIds()) {
            Folder folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

            // Validar que la carpeta pertenezca a la misma área
            if (!folder.getArea().getAreaId().equals(document.getArea().getAreaId())) {
                throw new IllegalArgumentException("La carpeta debe pertenecer a la misma área del documento");
            }

            DocumentFolder documentFolder = new DocumentFolder();
            documentFolder.setDocument(document);
            documentFolder.setFolder(folder);
            documentFolder.setAssignedBy(user);
            documentFolderRepository.save(documentFolder);
        }

        return mapToDetailResponse(document);
    }

    @Override
    public DocumentDetailResponse toggleDocumentStatus(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        document.setIsActive(!document.getIsActive());
        Document updatedDocument = documentRepository.save(document);

        return mapToDetailResponse(updatedDocument);
    }

    @Override
    public void deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", "id", documentId));

        // Soft delete
        document.setIsActive(false);
        documentRepository.save(document);

        // Nota: NO eliminamos el archivo físico para preservar datos
    }

    // Métodos auxiliares de mapeo

    private DocumentResponse mapToResponse(Document document) {
        DocumentResponse response = new DocumentResponse();
        response.setDocumentId(document.getDocumentId());
        response.setDocumentTitle(document.getDocumentTitle());
        response.setYear(document.getYear());
        response.setAreaId(document.getArea().getAreaId());
        response.setAreaName(document.getArea().getAreaName());
        response.setFileSize(document.getFileSize());
        response.setFileSizeFormatted(formatFileSize(document.getFileSize()));
        response.setIsActive(document.getIsActive());
        response.setUploadedByUsername(document.getUploadedBy().getUsername());
        response.setUploadedAt(document.getUploadedAt());

        // Tipos documentales
        List<String> types = documentTypeAssignmentRepository.findByDocumentDocumentId(document.getDocumentId())
                .stream()
                .map(dta -> dta.getDocumentType().getTypeName())
                .collect(Collectors.toList());
        response.setDocumentTypes(types);

        // Carpetas
        List<String> folders = documentFolderRepository.findByDocumentDocumentId(document.getDocumentId())
                .stream()
                .map(df -> df.getFolder().getFolderName())
                .collect(Collectors.toList());
        response.setFolders(folders);

        return response;
    }

    private DocumentDetailResponse mapToDetailResponse(Document document) {
        DocumentDetailResponse response = new DocumentDetailResponse();
        response.setDocumentId(document.getDocumentId());
        response.setDocumentTitle(document.getDocumentTitle());
        response.setFilePath(document.getFilePath());
        response.setFileHash(document.getFileHash());
        response.setYear(document.getYear());
        response.setAreaId(document.getArea().getAreaId());
        response.setAreaName(document.getArea().getAreaName());
        response.setFileSize(document.getFileSize());
        response.setFileSizeFormatted(formatFileSize(document.getFileSize()));
        response.setIsActive(document.getIsActive());
        response.setUploadedByUsername(document.getUploadedBy().getUsername());
        response.setUploadedAt(document.getUploadedAt());

        // Tipos documentales con detalle
        List<DocumentDetailResponse.DocumentTypeInfo> types = documentTypeAssignmentRepository
                .findByDocumentDocumentId(document.getDocumentId())
                .stream()
                .map(dta -> new DocumentDetailResponse.DocumentTypeInfo(
                        dta.getDocumentType().getDocTypeId(),
                        dta.getDocumentType().getTypeName()
                ))
                .collect(Collectors.toList());
        response.setDocumentTypes(types);

        // Carpetas con detalle
        List<DocumentDetailResponse.FolderInfo> folders = documentFolderRepository
                .findByDocumentDocumentId(document.getDocumentId())
                .stream()
                .map(df -> new DocumentDetailResponse.FolderInfo(
                        df.getFolder().getFolderId(),
                        df.getFolder().getFolderName()
                ))
                .collect(Collectors.toList());
        response.setFolders(folders);

        return response;
    }

    private String formatFileSize(Long bytes) {
        if (bytes == null) return "0 B";

        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}