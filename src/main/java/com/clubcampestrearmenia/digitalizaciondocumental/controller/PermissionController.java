package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.PermissionGrantRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.MessageResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.PermissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    // Otorgar permiso a usuario (solo admin)
    @PostMapping("/user/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<PermissionResponse> grantPermission(
            @PathVariable Long userId,
            @Valid @RequestBody PermissionGrantRequest request,
            Authentication authentication) {

        PermissionResponse response = permissionService.grantPermission(
                userId, request, authentication.getName()
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Obtener permisos de un usuario
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PermissionResponse>> getUserPermissions(@PathVariable Long userId) {
        List<PermissionResponse> permissions = permissionService.getUserPermissions(userId);
        return ResponseEntity.ok(permissions);
    }

    // Obtener permisos vigentes de un usuario
    @GetMapping("/user/{userId}/valid")
    public ResponseEntity<List<PermissionResponse>> getValidUserPermissions(@PathVariable Long userId) {
        List<PermissionResponse> permissions = permissionService.getValidUserPermissions(userId);
        return ResponseEntity.ok(permissions);
    }

    // Obtener permisos que expiran pronto (solo admin)
    @GetMapping("/expiring")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionResponse>> getExpiringPermissions() {
        List<PermissionResponse> permissions = permissionService.getExpiringPermissions();
        return ResponseEntity.ok(permissions);
    }

    // Actualizar permiso (solo admin)
    @PutMapping("/{permissionId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<PermissionResponse> updatePermission(
            @PathVariable Long permissionId,
            @Valid @RequestBody PermissionGrantRequest request) {

        PermissionResponse response = permissionService.updatePermission(permissionId, request);
        return ResponseEntity.ok(response);
    }

    // Revocar permiso específico (solo admin)
    @DeleteMapping("/{permissionId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> revokePermission(@PathVariable Long permissionId) {
        permissionService.revokePermission(permissionId);
        return ResponseEntity.ok(new MessageResponse("Permiso revocado exitosamente"));
    }

    // Revocar todos los permisos de un usuario en un área (solo admin)
    @DeleteMapping("/user/{userId}/area/{areaId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> revokeUserPermissionsInArea(
            @PathVariable Long userId,
            @PathVariable Long areaId) {

        permissionService.revokeUserPermissionsInArea(userId, areaId);
        return ResponseEntity.ok(new MessageResponse("Permisos revocados exitosamente"));
    }
}