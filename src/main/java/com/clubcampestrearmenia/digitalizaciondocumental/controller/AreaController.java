package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.AreaCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.AreaUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.AreaResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.MessageResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.AreaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/areas")
public class AreaController {

    @Autowired
    private AreaService areaService;

    // Crear nueva área (solo administradores)
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<AreaResponse> createArea(@Valid @RequestBody AreaCreateRequest request) {
        AreaResponse response = areaService.createArea(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Obtener todas las áreas
    @GetMapping
    public ResponseEntity<List<AreaResponse>> getAllAreas() {
        List<AreaResponse> areas = areaService.getAllAreas();
        return ResponseEntity.ok(areas);
    }

    // Obtener solo áreas activas
    @GetMapping("/active")
    public ResponseEntity<List<AreaResponse>> getActiveAreas() {
        List<AreaResponse> areas = areaService.getActiveAreas();
        return ResponseEntity.ok(areas);
    }

    // Obtener área por ID
    @GetMapping("/{areaId}")
    public ResponseEntity<AreaResponse> getAreaById(@PathVariable Long areaId) {
        AreaResponse area = areaService.getAreaById(areaId);
        return ResponseEntity.ok(area);
    }

    // Actualizar área
    @PutMapping("/{areaId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<AreaResponse> updateArea(
            @PathVariable Long areaId,
            @Valid @RequestBody AreaUpdateRequest request) {
        AreaResponse response = areaService.updateArea(areaId, request);
        return ResponseEntity.ok(response);
    }

    // Activar/Desactivar área
    @PatchMapping("/{areaId}/toggle-status")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<AreaResponse> toggleAreaStatus(@PathVariable Long areaId) {
        AreaResponse response = areaService.toggleAreaStatus(areaId);
        return ResponseEntity.ok(response);
    }

    // Eliminar área (soft delete)
    @DeleteMapping("/{areaId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<MessageResponse> deleteArea(@PathVariable Long areaId) {
        areaService.deleteArea(areaId);
        return ResponseEntity.ok(new MessageResponse("Área desactivada exitosamente"));
    }
}