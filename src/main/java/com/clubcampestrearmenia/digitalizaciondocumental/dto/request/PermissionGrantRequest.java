package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PermissionGrantRequest {

    @NotNull(message = "El área es obligatoria")
    private Long areaId;

    private Boolean canView = false;

    private Boolean canUpload = false;

    private Boolean canCreateFolders = false;

    private Boolean canAssignDocs = false;

    // NULL = permiso permanente
    private LocalDateTime expiresAt;
}