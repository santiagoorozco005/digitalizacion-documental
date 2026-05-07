package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.Data;

@Data
public class DocumentTypeResponse {
    private Long documentTypeId;
    private String documentTypeName;
    private String description;
    private Boolean isActive;
}
