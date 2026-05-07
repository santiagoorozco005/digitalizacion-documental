package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderTreeResponse {
    private Long folderId;
    private String folderName;
    private Long areaId;
    private String areaName;
    private Boolean isSystemFolder;
    private Boolean isActive;
    private Integer level;                          // Nivel en el árbol (0 = raíz)
    private Long totalDocuments;
    private List<FolderTreeResponse> children;      // Subcarpetas

    public FolderTreeResponse(Long folderId, String folderName, Long areaId,
                              String areaName, Boolean isSystemFolder, Boolean isActive,
                              Integer level, Long totalDocuments) {
        this.folderId = folderId;
        this.folderName = folderName;
        this.areaId = areaId;
        this.areaName = areaName;
        this.isSystemFolder = isSystemFolder;
        this.isActive = isActive;
        this.level = level;
        this.totalDocuments = totalDocuments;
        this.children = new ArrayList<>();
    }
}