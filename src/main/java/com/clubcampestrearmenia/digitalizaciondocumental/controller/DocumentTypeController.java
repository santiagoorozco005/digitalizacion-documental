package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.DocumentTypeResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.DocumentType;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.DocumentTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/document-types")
public class DocumentTypeController {

    @Autowired
    private DocumentTypeRepository documentTypeRepository;

    @GetMapping
    public ResponseEntity<List<DocumentTypeResponse>> getAllDocumentTypes() {
        List<DocumentTypeResponse> types = documentTypeRepository.findAll()
                .stream()
                .filter(DocumentType::getIsActive)
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(types);
    }

    private DocumentTypeResponse mapToResponse(DocumentType type) {
        DocumentTypeResponse response = new DocumentTypeResponse();
        response.setDocumentTypeId(type.getDocTypeId());
        response.setDocumentTypeName(type.getTypeName());
        response.setDescription(type.getDescription());
        response.setIsActive(type.getIsActive());
        return response;
    }
}