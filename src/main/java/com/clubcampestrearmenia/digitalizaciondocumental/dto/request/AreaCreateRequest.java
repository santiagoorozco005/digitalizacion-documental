package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AreaCreateRequest {

    @NotBlank(message = "El nombre del área es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String areaName;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String description;
}