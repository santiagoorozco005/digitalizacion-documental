package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import lombok.Data;

@Data
public class FolderMoveRequest {
    // NULL para mover a la raíz, o ID de la nueva carpeta padre
    private Long newParentFolderId;
}