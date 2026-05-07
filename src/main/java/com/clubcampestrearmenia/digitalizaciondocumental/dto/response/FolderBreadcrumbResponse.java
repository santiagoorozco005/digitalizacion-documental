package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderBreadcrumbResponse {
    private Long folderId;
    private String folderName;
    private List<BreadcrumbItem> breadcrumb;  // Ruta completa

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreadcrumbItem {
        private Long folderId;
        private String folderName;
        private Integer level;
    }
}