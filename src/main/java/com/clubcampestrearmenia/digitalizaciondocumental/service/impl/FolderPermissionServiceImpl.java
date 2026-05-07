package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderPermissionRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.EffectivePermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderPermissionResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Folder;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.FolderPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.User;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.FolderPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class FolderPermissionServiceImpl implements FolderPermissionService {

    @Autowired
    private FolderPermissionRepository folderPermissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Override
    public FolderPermissionResponse grantPermission(Long userId, FolderPermissionRequest request, String grantedByUsername) {
        // Obtener usuario
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        // Obtener carpeta
        Folder folder = folderRepository.findById(request.getFolderId())
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", request.getFolderId()));

        // Obtener quien otorga el permiso
        User grantedBy = userRepository.findByUsername(grantedByUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", grantedByUsername));

        // Verificar si ya existe un permiso
        Optional<FolderPermission> existingPermission = folderPermissionRepository
                .findByFolderFolderIdAndUserUserId(request.getFolderId(), userId);

        FolderPermission permission;

        if (existingPermission.isPresent()) {
            // Actualizar permiso existente
            permission = existingPermission.get();
            permission.setCanView(request.getCanView());
            permission.setCanUpload(request.getCanUpload());
            permission.setCanCreateSubfolders(request.getCanCreateSubfolders());
            permission.setCanDelete(request.getCanDelete());
            permission.setInheritFromParent(request.getInheritFromParent());
            permission.setExpiresAt(request.getExpiresAt());
            permission.setIsActive(true);
        } else {
            // Crear nuevo permiso
            permission = new FolderPermission();
            permission.setFolder(folder);
            permission.setUser(user);
            permission.setCanView(request.getCanView());
            permission.setCanUpload(request.getCanUpload());
            permission.setCanCreateSubfolders(request.getCanCreateSubfolders());
            permission.setCanDelete(request.getCanDelete());
            permission.setInheritFromParent(request.getInheritFromParent());
            permission.setGrantedBy(grantedBy);
            permission.setExpiresAt(request.getExpiresAt());
            permission.setIsActive(true);
        }

        FolderPermission savedPermission = folderPermissionRepository.save(permission);

        return mapToResponse(savedPermission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FolderPermissionResponse> getUserPermissions(Long userId) {
        return folderPermissionRepository.findByUserUserIdAndIsActiveTrue(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FolderPermissionResponse> getFolderPermissions(Long folderId) {
        return folderPermissionRepository.findByFolderFolderIdAndIsActiveTrue(folderId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EffectivePermissionResponse getEffectivePermission(Long userId, Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", userId));

        EffectivePermissionResponse response = new EffectivePermissionResponse();
        response.setFolderId(folderId);
        response.setFolderName(folder.getFolderName());
        response.setUserId(userId);
        response.setUsername(user.getUsername());

        // 1. Verificar permiso directo en la carpeta
        Optional<FolderPermission> directPermission = folderPermissionRepository
                .findValidPermission(folderId, userId, LocalDateTime.now());

        if (directPermission.isPresent()) {
            FolderPermission fp = directPermission.get();
            response.setCanView(fp.getCanView());
            response.setCanUpload(fp.getCanUpload());
            response.setCanCreateSubfolders(fp.getCanCreateSubfolders());
            response.setCanDelete(fp.getCanDelete());
            response.setSource("DIRECT");
            response.setSourcePermissionId(fp.getFolderPermissionId());
            return response;
        }

        // 2. Verificar herencia de carpeta padre
        if (folder.getParentFolder() != null) {
            Optional<FolderPermission> parentPermission = folderPermissionRepository
                    .findValidPermission(folder.getParentFolder().getFolderId(), userId, LocalDateTime.now());

            if (parentPermission.isPresent()) {
                FolderPermission fp = parentPermission.get();
                if (fp.getInheritFromParent()) {
                    response.setCanView(fp.getCanView());
                    response.setCanUpload(fp.getCanUpload());
                    response.setCanCreateSubfolders(fp.getCanCreateSubfolders());
                    response.setCanDelete(fp.getCanDelete());
                    response.setSource("INHERITED");
                    response.setSourcePermissionId(fp.getFolderPermissionId());
                    return response;
                }
            }
        }

        // 3. Verificar permiso a nivel de área
        Optional<UserPermission> areaPermission = userPermissionRepository
                .findByUserUserIdAndAreaAreaId(userId, folder.getArea().getAreaId());

        if (areaPermission.isPresent() && areaPermission.get().isValid()) {
            UserPermission up = areaPermission.get();
            response.setCanView(up.getCanView());
            response.setCanUpload(up.getCanUpload());
            response.setCanCreateSubfolders(up.getCanCreateFolders());
            response.setCanDelete(up.getCanCreateFolders());
            response.setSource("AREA");
            response.setSourcePermissionId(up.getPermissionId());
            return response;
        }

        // 4. No tiene permisos
        response.setCanView(false);
        response.setCanUpload(false);
        response.setCanCreateSubfolders(false);
        response.setCanDelete(false);
        response.setSource("NONE");
        response.setSourcePermissionId(null);

        return response;
    }

    @Override
    public FolderPermissionResponse updatePermission(Long permissionId, FolderPermissionRequest request) {
        FolderPermission permission = folderPermissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso de carpeta", "id", permissionId));

        permission.setCanView(request.getCanView());
        permission.setCanUpload(request.getCanUpload());
        permission.setCanCreateSubfolders(request.getCanCreateSubfolders());
        permission.setCanDelete(request.getCanDelete());
        permission.setInheritFromParent(request.getInheritFromParent());
        permission.setExpiresAt(request.getExpiresAt());

        FolderPermission updatedPermission = folderPermissionRepository.save(permission);
        return mapToResponse(updatedPermission);
    }

    @Override
    public void revokePermission(Long permissionId) {
        FolderPermission permission = folderPermissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso de carpeta", "id", permissionId));

        permission.setIsActive(false);
        folderPermissionRepository.save(permission);
    }

    @Override
    public void revokeUserPermissionsInFolder(Long userId, Long folderId) {
        Optional<FolderPermission> permission = folderPermissionRepository
                .findByFolderFolderIdAndUserUserId(folderId, userId);

        permission.ifPresent(p -> {
            p.setIsActive(false);
            folderPermissionRepository.save(p);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<FolderPermissionResponse> getExpiringPermissions() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysLater = now.plusDays(7);

        return folderPermissionRepository.findExpiringPermissions(now, sevenDaysLater)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Método auxiliar de mapeo
    private FolderPermissionResponse mapToResponse(FolderPermission permission) {
        FolderPermissionResponse response = new FolderPermissionResponse();
        response.setFolderPermissionId(permission.getFolderPermissionId());
        response.setFolderId(permission.getFolder().getFolderId());
        response.setFolderName(permission.getFolder().getFolderName());
        response.setFolderPath(buildFolderPath(permission.getFolder()));
        response.setUserId(permission.getUser().getUserId());
        response.setUsername(permission.getUser().getUsername());
        response.setCanView(permission.getCanView());
        response.setCanUpload(permission.getCanUpload());
        response.setCanCreateSubfolders(permission.getCanCreateSubfolders());
        response.setCanDelete(permission.getCanDelete());
        response.setInheritFromParent(permission.getInheritFromParent());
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

    // Construir ruta completa de carpeta
    private String buildFolderPath(Folder folder) {
        List<String> path = new ArrayList<>();
        Folder current = folder;

        while (current != null) {
            path.add(0, current.getFolderName());
            current = current.getParentFolder();
        }

        return String.join(" / ", path);
    }
}