package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HideDocumentRequest {

    @NotNull(message = "La fecha de ocultamiento es obligatoria")
    private LocalDateTime hiddenUntil;
}