package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class DocumentAssignFoldersRequest {

    @NotEmpty(message = "Debe especificar al menos una carpeta")
    private List<Long> folderIds;
}