package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FolderPermissionRequest {

    @NotNull(message = "La carpeta es obligatoria")
    private Long folderId;

    private Boolean canView = false;

    private Boolean canUpload = false;

    private Boolean canCreateSubfolders = false;

    private Boolean canDelete = false;

    private Boolean inheritFromParent = true;

    // NULL = permiso permanente
    private LocalDateTime expiresAt;
}