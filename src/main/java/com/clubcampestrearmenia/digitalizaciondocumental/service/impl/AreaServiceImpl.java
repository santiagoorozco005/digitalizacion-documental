package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.AreaCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.AreaUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.AreaResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.DuplicateResourceException;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.AreaRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.DocumentRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.AreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AreaServiceImpl implements AreaService {

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private FolderRepository folderRepository;

    @Override
    public AreaResponse createArea(AreaCreateRequest request) {
        // Validar que no exista otra área con el mismo nombre
        if (areaRepository.findByAreaName(request.getAreaName()).isPresent()) {
            throw new DuplicateResourceException("Área", "nombre", request.getAreaName());
        }

        // Crear la entidad
        Area area = new Area();
        area.setAreaName(request.getAreaName());
        area.setDescription(request.getDescription());
        area.setIsActive(true);

        // Guardar
        Area savedArea = areaRepository.save(area);

        return mapToResponse(savedArea);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaResponse> getAllAreas() {
        return areaRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaResponse> getActiveAreas() {
        return areaRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AreaResponse getAreaById(Long areaId) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", areaId));

        return mapToResponse(area);
    }

    @Override
    public AreaResponse updateArea(Long areaId, AreaUpdateRequest request) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", areaId));

        // Validar nombre único si se está cambiando
        if (request.getAreaName() != null && !request.getAreaName().equals(area.getAreaName())) {
            if (areaRepository.findByAreaName(request.getAreaName()).isPresent()) {
                throw new DuplicateResourceException("Área", "nombre", request.getAreaName());
            }
            area.setAreaName(request.getAreaName());
        }

        // Actualizar descripción
        if (request.getDescription() != null) {
            area.setDescription(request.getDescription());
        }

        // Actualizar estado
        if (request.getIsActive() != null) {
            area.setIsActive(request.getIsActive());
        }

        Area updatedArea = areaRepository.save(area);
        return mapToResponse(updatedArea);
    }

    @Override
    public AreaResponse toggleAreaStatus(Long areaId) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", areaId));

        area.setIsActive(!area.getIsActive());
        Area updatedArea = areaRepository.save(area);

        return mapToResponse(updatedArea);
    }

    @Override
    public void deleteArea(Long areaId) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", areaId));

        // Soft delete
        area.setIsActive(false);
        areaRepository.save(area);
    }

    // Método auxiliar para mapear Entity -> DTO
    private AreaResponse mapToResponse(Area area) {
        AreaResponse response = new AreaResponse();
        response.setAreaId(area.getAreaId());
        response.setAreaName(area.getAreaName());
        response.setDescription(area.getDescription());
        response.setIsActive(area.getIsActive());
        response.setCreatedAt(area.getCreatedAt());

        // Contar estadísticas
        response.setTotalUsers(userRepository.countByPrimaryAreaAndIsActiveTrue(area));
        response.setTotalDocuments(documentRepository.countByAreaAndIsActiveTrue(area));
        response.setTotalFolders(folderRepository.countByAreaAndIsActiveTrue(area));

        return response;
    }
}