package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class DocumentUploadRequest {

    @NotBlank(message = "El título es obligatorio")
    private String documentTitle;

    @NotNull(message = "El año es obligatorio")
    private Integer year;

    @NotNull(message = "El área es obligatoria")
    private Long areaId;

    @NotEmpty(message = "Debe asignar al menos un tipo documental")
    private List<Long> documentTypeIds;

    @NotEmpty(message = "Debe asignar el documento a al menos una carpeta")
    private List<Long> folderIds;

    // Métodos para obtener valores únicos
    public Set<Long> getUniqueDocumentTypeIds() {
        return new HashSet<>(documentTypeIds);
    }

    public Set<Long> getUniqueFolderIds() {
        return new HashSet<>(folderIds);
    }
}