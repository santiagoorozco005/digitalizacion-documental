package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderResponse {
    private Long folderId;
    private String folderName;
    private Long parentFolderId;
    private String parentFolderName;
    private Long areaId;
    private String areaName;
    private Boolean isSystemFolder;
    private Boolean isActive;
    private String createdByUsername;
    private LocalDateTime createdAt;
    private Long totalSubfolders;    // Cantidad de subcarpetas
    private Long totalDocuments;     // Cantidad de documentos en esta carpeta
}