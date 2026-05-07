package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderMoveRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderBreadcrumbResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderTreeResponse;

import java.util.List;

public interface FolderService {

    // Crear carpeta
    FolderResponse createFolder(FolderCreateRequest request, String username);

    // Obtener árbol de carpetas de un área
    List<FolderTreeResponse> getFolderTree(Long areaId, String username);

    // Obtener carpeta por ID
    FolderResponse getFolderById(Long folderId);

    // Obtener ruta completa (breadcrumb)
    FolderBreadcrumbResponse getFolderBreadcrumb(Long folderId);

    // Listar subcarpetas de una carpeta
    List<FolderResponse> getSubfolders(Long parentFolderId);

    // Actualizar carpeta (renombrar)
    FolderResponse updateFolder(Long folderId, FolderUpdateRequest request);

    // Mover carpeta a otra ubicación
    FolderResponse moveFolder(Long folderId, FolderMoveRequest request);

    // Activar/Desactivar carpeta
    FolderResponse toggleFolderStatus(Long folderId);

    // Eliminar carpeta (soft delete)
    void deleteFolder(Long folderId);
}