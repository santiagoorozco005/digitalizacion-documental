package com.clubcampestrearmenia.digitalizaciondocumental.util;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.Folder;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.FolderPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserPermissionRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class PermissionValidator {

    private final FolderPermissionRepository folderPermissionRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final FolderRepository folderRepository;

    // Constructor injection (recomendado sobre @Autowired)
    public PermissionValidator(FolderPermissionRepository folderPermissionRepository,
                               UserPermissionRepository userPermissionRepository,
                               FolderRepository folderRepository) {
        this.folderPermissionRepository = folderPermissionRepository;
        this.userPermissionRepository = userPermissionRepository;
        this.folderRepository = folderRepository;
    }

    /**
     * Verificar si un usuario puede ver una carpeta
     */
    public boolean canViewFolder(Long userId, Long folderId) {
        return hasPermission(userId, folderId, "view");
    }

    /**
     * Verificar si un usuario puede subir documentos a una carpeta
     */
    public boolean canUploadToFolder(Long userId, Long folderId) {
        return hasPermission(userId, folderId, "upload");
    }

    /**
     * Verificar si un usuario puede crear subcarpetas
     */
    public boolean canCreateSubfoldersIn(Long userId, Long folderId) {
        return hasPermission(userId, folderId, "create_subfolders");
    }

    /**
     * Verificar si un usuario puede eliminar contenido de una carpeta
     */
    public boolean canDeleteFromFolder(Long userId, Long folderId) {
        return hasPermission(userId, folderId, "delete");
    }

    /**
     * Método principal para verificar permisos
     */
    private boolean hasPermission(Long userId, Long folderId, String permissionType) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder == null) return false;

        // 1. Verificar permiso directo en la carpeta
        Optional<FolderPermission> directPermission = folderPermissionRepository
                .findValidPermission(folderId, userId, LocalDateTime.now());

        if (directPermission.isPresent()) {
            FolderPermission fp = directPermission.get();
            return checkPermissionType(fp, permissionType);
        }

        // 2. Verificar herencia de carpeta padre
        if (folder.getParentFolder() != null) {
            Optional<FolderPermission> parentPermission = folderPermissionRepository
                    .findValidPermission(folder.getParentFolder().getFolderId(), userId, LocalDateTime.now());

            if (parentPermission.isPresent()) {
                FolderPermission fp = parentPermission.get();
                if (fp.getInheritFromParent()) {
                    return checkPermissionType(fp, permissionType);
                }
            }
        }

        // 3. Verificar permiso a nivel de área
        Optional<UserPermission> areaPermission = userPermissionRepository
                .findByUserUserIdAndAreaAreaId(userId, folder.getArea().getAreaId());

        if (areaPermission.isPresent() && areaPermission.get().isValid()) {
            UserPermission up = areaPermission.get();
            return checkAreaPermissionType(up, permissionType);
        }

        // 4. No tiene permiso
        return false;
    }

    private boolean checkPermissionType(FolderPermission fp, String type) {
        return switch (type) {
            case "view" -> fp.getCanView();
            case "upload" -> fp.getCanUpload();
            case "create_subfolders" -> fp.getCanCreateSubfolders();
            case "delete" -> fp.getCanDelete();
            default -> false;
        };
    }

    private boolean checkAreaPermissionType(UserPermission up, String type) {
        return switch (type) {
            case "view" -> up.getCanView();
            case "upload" -> up.getCanUpload();
            case "create_subfolders", "delete" -> up.getCanCreateFolders();
            default -> false;
        };
    }
}