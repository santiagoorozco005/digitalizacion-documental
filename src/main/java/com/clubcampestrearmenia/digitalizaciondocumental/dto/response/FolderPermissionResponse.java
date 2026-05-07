package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderPermissionResponse {
    private Long folderPermissionId;
    private Long folderId;
    private String folderName;
    private String folderPath;  // Ruta completa de la carpeta
    private Long userId;
    private String username;
    private Boolean canView;
    private Boolean canUpload;
    private Boolean canCreateSubfolders;
    private Boolean canDelete;
    private Boolean inheritFromParent;
    private String grantedByUsername;
    private LocalDateTime grantedAt;
    private LocalDateTime expiresAt;
    private Boolean isActive;
    private Boolean isExpired;
    private Boolean isPermanent;
}