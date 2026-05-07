package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderPermissionRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.EffectivePermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderPermissionResponse;

import java.util.List;

public interface FolderPermissionService {

    // Otorgar permiso en carpeta
    FolderPermissionResponse grantPermission(Long userId, FolderPermissionRequest request, String grantedByUsername);

    // Obtener permisos de un usuario
    List<FolderPermissionResponse> getUserPermissions(Long userId);

    // Obtener permisos de una carpeta
    List<FolderPermissionResponse> getFolderPermissions(Long folderId);

    // Obtener permiso efectivo de un usuario en una carpeta (considerando herencia)
    EffectivePermissionResponse getEffectivePermission(Long userId, Long folderId);

    // Actualizar permiso
    FolderPermissionResponse updatePermission(Long permissionId, FolderPermissionRequest request);

    // Revocar permiso
    void revokePermission(Long permissionId);

    // Revocar todos los permisos de un usuario en una carpeta
    void revokeUserPermissionsInFolder(Long userId, Long folderId);

    // Obtener permisos que expiran pronto
    List<FolderPermissionResponse> getExpiringPermissions();
}