package com.clubcampestrearmenia.digitalizaciondocumental.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class DocumentUpdateRequest {
    private String documentTitle;
    private Integer year;
    private List<Long> documentTypeIds;
}