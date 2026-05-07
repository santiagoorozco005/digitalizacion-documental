package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResponse {
    private Long permissionId;
    private Long userId;
    private String username;
    private Long areaId;
    private String areaName;
    private Boolean canView;
    private Boolean canUpload;
    private Boolean canCreateFolders;
    private Boolean canAssignDocs;
    private String grantedByUsername;
    private LocalDateTime grantedAt;
    private LocalDateTime expiresAt;
    private Boolean isActive;
    private Boolean isExpired;      // Calculado
    private Boolean isPermanent;    // expiresAt == null
}