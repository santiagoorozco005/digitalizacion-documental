package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DocumentResponse {
    private Long documentId;
    private String documentTitle;
    private Integer year;
    private Long areaId;
    private String areaName;
    private Long fileSize;
    private String fileSizeFormatted;
    private Boolean isActive;
    private String uploadedByUsername;
    private LocalDateTime uploadedAt;
    private List<String> documentTypes;
    private List<String> folders;
    private LocalDateTime hiddenUntil;
    private String hiddenBy;
    private LocalDateTime hiddenAt;
}