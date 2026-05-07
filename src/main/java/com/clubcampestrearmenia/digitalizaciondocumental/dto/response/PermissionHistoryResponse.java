package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionHistoryResponse {
    private Long historyId;
    private Long permissionId;
    private Long userId;
    private String username;
    private Long areaId;
    private String areaName;
    private String action;  // GRANTED, UPDATED, REVOKED, EXPIRED
    private Boolean canView;
    private Boolean canUpload;
    private Boolean canCreateFolders;
    private Boolean canAssignDocs;
    private LocalDateTime expiresAt;
    private String performedBy;
    private LocalDateTime performedAt;
    private String notes;
}