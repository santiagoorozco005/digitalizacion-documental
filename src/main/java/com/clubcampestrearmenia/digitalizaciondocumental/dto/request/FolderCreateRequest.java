package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FolderCreateRequest {

    @NotBlank(message = "El nombre de la carpeta es obligatorio")
    @Size(min = 1, max = 255, message = "El nombre debe tener entre 1 y 255 caracteres")
    private String folderName;

    @NotNull(message = "El área es obligatoria")
    private Long areaId;

    // NULL si es carpeta raíz, o el ID de la carpeta padre
    private Long parentFolderId;
}