package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.AreaCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.AreaUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.AreaResponse;

import java.util.List;

public interface AreaService {

    // Crear nueva área
    AreaResponse createArea(AreaCreateRequest request);

    // Obtener todas las áreas
    List<AreaResponse> getAllAreas();

    // Obtener solo áreas activas
    List<AreaResponse> getActiveAreas();

    // Obtener área por ID
    AreaResponse getAreaById(Long areaId);

    // Actualizar área
    AreaResponse updateArea(Long areaId, AreaUpdateRequest request);

    // Activar/Desactivar área
    AreaResponse toggleAreaStatus(Long areaId);

    // Eliminar área (soft delete)
    void deleteArea(Long areaId);
}