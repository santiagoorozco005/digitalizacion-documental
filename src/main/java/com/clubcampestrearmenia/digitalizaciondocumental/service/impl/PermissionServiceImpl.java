package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.PermissionGrantRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.User;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.AreaRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.PermissionHistoryService;
import com.clubcampestrearmenia.digitalizaciondocumental.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionHistoryService historyService;

    @Autowired
    private UserPermissionRepository permissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Override
    public PermissionResponse grantPermission(Long userId, PermissionGrantRequest request, String grantedByUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        Area area = areaRepository.findById(request.getAreaId())
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", request.getAreaId()));

        User grantedBy = userRepository.findByUsername(grantedByUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", grantedByUsername));

        Optional<UserPermission> existingPermission = permissionRepository
                .findByUserUserIdAndAreaAreaId(userId, request.getAreaId());

        UserPermission permission;
        String action;
        String notes;

        if (existingPermission.isPresent()) {
            permission = existingPermission.get();
            permission.setCanView(request.getCanView());
            permission.setCanUpload(request.getCanUpload());
            permission.setCanCreateFolders(request.getCanCreateFolders());
            permission.setCanAssignDocs(request.getCanAssignDocs());
            permission.setExpiresAt(request.getExpiresAt());
            permission.setIsActive(true);
            action = "UPDATED";
            notes = "Permiso actualizado";
        } else {
            permission = new UserPermission();
            permission.setUser(user);
            permission.setArea(area);
            permission.setCanView(request.getCanView());
            permission.setCanUpload(request.getCanUpload());
            permission.setCanCreateFolders(request.getCanCreateFolders());
            permission.setCanAssignDocs(request.getCanAssignDocs());
            permission.setGrantedBy(grantedBy);
            permission.setExpiresAt(request.getExpiresAt());
            permission.setIsActive(true);
            action = "GRANTED";
            notes = "Permiso otorgado";
        }

        UserPermission savedPermission = permissionRepository.save(permission);

        // REGISTRAR EN HISTORIAL
        historyService.logPermissionAction(savedPermission, action, grantedByUsername, notes);

        return mapToResponse(savedPermission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getUserPermissions(Long userId) {
        return permissionRepository.findByUserUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getValidUserPermissions(Long userId) {
        return permissionRepository.findValidPermissionsByUserId(userId, LocalDateTime.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void revokePermission(Long permissionId) {
        UserPermission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso", "id", permissionId));

        permission.setIsActive(false);
        permissionRepository.save(permission);

        // REGISTRAR EN HISTORIAL
        historyService.logPermissionAction(permission, "REVOKED", "admin", "Permiso revocado manualmente");
    }

    @Override
    public void revokeUserPermissionsInArea(Long userId, Long areaId) {
        Optional<UserPermission> permission = permissionRepository
                .findByUserUserIdAndAreaAreaId(userId, areaId);

        permission.ifPresent(p -> {
            p.setIsActive(false);
            permissionRepository.save(p);
        });
    }

    @Override
    public PermissionResponse updatePermission(Long permissionId, PermissionGrantRequest request) {
        UserPermission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso", "id", permissionId));

        permission.setCanView(request.getCanView());
        permission.setCanUpload(request.getCanUpload());
        permission.setCanCreateFolders(request.getCanCreateFolders());
        permission.setCanAssignDocs(request.getCanAssignDocs());
        permission.setExpiresAt(request.getExpiresAt());

        UserPermission updatedPermission = permissionRepository.save(permission);

        // REGISTRAR EN HISTORIAL
        historyService.logPermissionAction(updatedPermission, "UPDATED", "admin", "Permiso actualizado");

        return mapToResponse(updatedPermission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getExpiringPermissions() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysLater = now.plusDays(7);

        return permissionRepository.findExpiringPermissions(now, sevenDaysLater)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Método auxiliar de mapeo

    private PermissionResponse mapToResponse(UserPermission permission) {
        PermissionResponse response = new PermissionResponse();
        response.setPermissionId(permission.getPermissionId());
        response.setUserId(permission.getUser().getUserId());
        response.setUsername(permission.getUser().getUsername());
        response.setAreaId(permission.getArea().getAreaId());
        response.setAreaName(permission.getArea().getAreaName());
        response.setCanView(permission.getCanView());
        response.setCanUpload(permission.getCanUpload());
        response.setCanCreateFolders(permission.getCanCreateFolders());
        response.setCanAssignDocs(permission.getCanAssignDocs());
        response.setGrantedByUsername(permission.getGrantedBy().getUsername());
        response.setGrantedAt(permission.getGrantedAt());
        response.setExpiresAt(permission.getExpiresAt());
        response.setIsActive(permission.getIsActive());

        // Calcular si está expirado
        response.setIsExpired(permission.getExpiresAt() != null &&
                LocalDateTime.now().isAfter(permission.getExpiresAt()));

        // Es permanente si no tiene fecha de expiración
        response.setIsPermanent(permission.getExpiresAt() == null);

        return response;
    }
}