package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EffectivePermissionResponse {
    private Long folderId;
    private String folderName;
    private Long userId;
    private String username;
    private Boolean canView;
    private Boolean canUpload;
    private Boolean canCreateSubfolders;
    private Boolean canDelete;
    private String source;  // "DIRECT", "INHERITED", "AREA", "NONE"
    private Long sourcePermissionId;  // ID del permiso de donde viene
}