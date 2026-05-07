package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderPermissionRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.EffectivePermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderPermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.MessageResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.FolderPermissionService;
import com.clubcampestrearmenia.digitalizaciondocumental.util.PermissionValidator;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/folder-permissions")
public class FolderPermissionController {

    @Autowired
    private FolderPermissionService folderPermissionService;

    @Autowired
    private PermissionValidator permissionValidator;

    // Otorgar permiso en carpeta (solo admin)
    @PostMapping("/user/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<FolderPermissionResponse> grantPermission(
            @PathVariable Long userId,
            @Valid @RequestBody FolderPermissionRequest request,
            Authentication authentication) {

        FolderPermissionResponse response = folderPermissionService.grantPermission(
                userId, request, authentication.getName()
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Obtener permisos de un usuario
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FolderPermissionResponse>> getUserPermissions(@PathVariable Long userId) {
        List<FolderPermissionResponse> permissions = folderPermissionService.getUserPermissions(userId);
        return ResponseEntity.ok(permissions);
    }

    // Obtener permisos de una carpeta
    @GetMapping("/folder/{folderId}")
    public ResponseEntity<List<FolderPermissionResponse>> getFolderPermissions(@PathVariable Long folderId) {
        List<FolderPermissionResponse> permissions = folderPermissionService.getFolderPermissions(folderId);
        return ResponseEntity.ok(permissions);
    }

    // Obtener permiso efectivo (considerando herencia)
    @GetMapping("/effective/user/{userId}/folder/{folderId}")
    public ResponseEntity<EffectivePermissionResponse> getEffectivePermission(
            @PathVariable Long userId,
            @PathVariable Long folderId) {

        EffectivePermissionResponse permission = folderPermissionService.getEffectivePermission(userId, folderId);
        return ResponseEntity.ok(permission);
    }

    // Verificar permisos específicos
    @GetMapping("/check/user/{userId}/folder/{folderId}")
    public ResponseEntity<Map<String, Boolean>> checkPermissions(
            @PathVariable Long userId,
            @PathVariable Long folderId) {

        Map<String, Boolean> permissions = new HashMap<>();
        permissions.put("canView", permissionValidator.canViewFolder(userId, folderId));
        permissions.put("canUpload", permissionValidator.canUploadToFolder(userId, folderId));
        permissions.put("canCreateSubfolders", permissionValidator.canCreateSubfoldersIn(userId, folderId));
        permissions.put("canDelete", permissionValidator.canDeleteFromFolder(userId, folderId));

        return ResponseEntity.ok(permissions);
    }

    // Obtener permisos que expiran pronto (solo admin)
    @GetMapping("/expiring")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<FolderPermissionResponse>> getExpiringPermissions() {
        List<FolderPermissionResponse> permissions = folderPermissionService.getExpiringPermissions();
        return ResponseEntity.ok(permissions);
    }

    // Actualizar permiso (solo admin)
    @PutMapping("/{permissionId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<FolderPermissionResponse> updatePermission(
            @PathVariable Long permissionId,
            @Valid @RequestBody FolderPermissionRequest request) {

        FolderPermissionResponse response = folderPermissionService.updatePermission(permissionId, request);
        return ResponseEntity.ok(response);
    }

    // Revocar permiso específico (solo admin)
    @DeleteMapping("/{permissionId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> revokePermission(@PathVariable Long permissionId) {
        folderPermissionService.revokePermission(permissionId);
        return ResponseEntity.ok(new MessageResponse("Permiso de carpeta revocado exitosamente"));
    }

    // Revocar todos los permisos de un usuario en una carpeta (solo admin)
    @DeleteMapping("/user/{userId}/folder/{folderId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> revokeUserPermissionsInFolder(
            @PathVariable Long userId,
            @PathVariable Long folderId) {

        folderPermissionService.revokeUserPermissionsInFolder(userId, folderId);
        return ResponseEntity.ok(new MessageResponse("Permisos de carpeta revocados exitosamente"));
    }
}
