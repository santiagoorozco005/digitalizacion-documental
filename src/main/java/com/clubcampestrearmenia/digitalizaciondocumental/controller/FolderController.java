package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.User;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.util.PermissionValidator;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderMoveRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderBreadcrumbResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderTreeResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.MessageResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.FolderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folders")
public class FolderController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PermissionValidator permissionValidator;

    @Autowired
    private FolderService folderService;

    // Crear carpeta
    @PostMapping
    public ResponseEntity<FolderResponse> createFolder(
            @Valid @RequestBody FolderCreateRequest request,
            Authentication authentication) {

        // Obtener usuario autenticado
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", authentication.getName()));

        // Si tiene carpeta padre, validar permiso
        if (request.getParentFolderId() != null) {
            if (!permissionValidator.canCreateSubfoldersIn(user.getUserId(), request.getParentFolderId())) {
                throw new SecurityException("No tienes permiso para crear subcarpetas en esta carpeta");
            }
        }

        FolderResponse response = folderService.createFolder(request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Obtener árbol de carpetas de un área
    @GetMapping("/tree/area/{areaId}")
    public ResponseEntity<List<FolderTreeResponse>> getFolderTree(
            @PathVariable Long areaId,
            Authentication authentication) {

        List<FolderTreeResponse> tree = folderService.getFolderTree(areaId, authentication.getName());
        return ResponseEntity.ok(tree);
    }

    // Obtener carpeta por ID
    @GetMapping("/{folderId}")
    public ResponseEntity<FolderResponse> getFolderById(
            @PathVariable Long folderId,
            Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", authentication.getName()));

        // Validar permiso de visualización
        if (!permissionValidator.canViewFolder(user.getUserId(), folderId)) {
            throw new SecurityException("No tienes permiso para ver esta carpeta");
        }

        FolderResponse folder = folderService.getFolderById(folderId);
        return ResponseEntity.ok(folder);
    }

    // Obtener ruta completa (breadcrumb)
    @GetMapping("/{folderId}/breadcrumb")
    public ResponseEntity<FolderBreadcrumbResponse> getFolderBreadcrumb(@PathVariable Long folderId) {
        FolderBreadcrumbResponse breadcrumb = folderService.getFolderBreadcrumb(folderId);
        return ResponseEntity.ok(breadcrumb);
    }

    // Listar subcarpetas
    @GetMapping("/{folderId}/subfolders")
    public ResponseEntity<List<FolderResponse>> getSubfolders(@PathVariable Long folderId) {
        List<FolderResponse> subfolders = folderService.getSubfolders(folderId);
        return ResponseEntity.ok(subfolders);
    }

    // Renombrar carpeta
    @PutMapping("/{folderId}")
    public ResponseEntity<FolderResponse> updateFolder(
            @PathVariable Long folderId,
            @Valid @RequestBody FolderUpdateRequest request) {
        FolderResponse response = folderService.updateFolder(folderId, request);
        return ResponseEntity.ok(response);
    }

    // Mover carpeta
    @PatchMapping("/{folderId}/move")
    public ResponseEntity<FolderResponse> moveFolder(
            @PathVariable Long folderId,
            @Valid @RequestBody FolderMoveRequest request) {
        FolderResponse response = folderService.moveFolder(folderId, request);
        return ResponseEntity.ok(response);
    }

    // Activar/Desactivar carpeta
    @PatchMapping("/{folderId}/toggle-status")
    public ResponseEntity<FolderResponse> toggleFolderStatus(@PathVariable Long folderId) {
        FolderResponse response = folderService.toggleFolderStatus(folderId);
        return ResponseEntity.ok(response);
    }

    // Eliminar carpeta (soft delete)
    @DeleteMapping("/{folderId}")
    public ResponseEntity<MessageResponse> deleteFolder(@PathVariable Long folderId) {
        folderService.deleteFolder(folderId);
        return ResponseEntity.ok(new MessageResponse("Carpeta desactivada exitosamente"));
    }
}