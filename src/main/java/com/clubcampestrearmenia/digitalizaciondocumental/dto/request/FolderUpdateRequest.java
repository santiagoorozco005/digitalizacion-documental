package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FolderUpdateRequest {

    @Size(min = 1, max = 255, message = "El nombre debe tener entre 1 y 255 caracteres")
    private String folderName;
}