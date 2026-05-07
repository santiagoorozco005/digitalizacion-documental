package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDetailResponse {
    private Long documentId;
    private String documentTitle;
    private String filePath;
    private String fileHash;
    private Integer year;
    private Long areaId;
    private String areaName;
    private Long fileSize;
    private String fileSizeFormatted;
    private Boolean isActive;
    private String uploadedByUsername;
    private LocalDateTime uploadedAt;
    private List<DocumentTypeInfo> documentTypes;
    private List<FolderInfo> folders;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentTypeInfo {
        private Long docTypeId;
        private String typeName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FolderInfo {
        private Long folderId;
        private String folderName;
    }
}