package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.PermissionGrantRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {

    // Otorgar permiso a usuario
    PermissionResponse grantPermission(Long userId, PermissionGrantRequest request, String grantedByUsername);

    // Obtener permisos de un usuario
    List<PermissionResponse> getUserPermissions(Long userId);

    // Obtener permisos vigentes de un usuario
    List<PermissionResponse> getValidUserPermissions(Long userId);

    // Revocar permiso específico
    void revokePermission(Long permissionId);

    // Revocar todos los permisos de un usuario en un área
    void revokeUserPermissionsInArea(Long userId, Long areaId);

    // Actualizar permiso
    PermissionResponse updatePermission(Long permissionId, PermissionGrantRequest request);

    // Obtener permisos que expiran pronto (próximos 7 días)
    List<PermissionResponse> getExpiringPermissions();
}