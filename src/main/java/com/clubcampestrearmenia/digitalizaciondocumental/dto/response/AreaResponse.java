package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaResponse {
    private Long areaId;
    private String areaName;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private Long totalUsers;        // Cantidad de usuarios en esta área
    private Long totalDocuments;    // Cantidad de documentos en esta área
    private Long totalFolders;      // Cantidad de carpetas en esta área
}