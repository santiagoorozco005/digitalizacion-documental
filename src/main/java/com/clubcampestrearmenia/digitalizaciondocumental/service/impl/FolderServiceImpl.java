package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderCreateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderMoveRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.request.FolderUpdateRequest;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderBreadcrumbResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.FolderTreeResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Folder;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.User;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.exception.ResourceNotFoundException;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.AreaRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.DocumentFolderRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FolderServiceImpl implements FolderService {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentFolderRepository documentFolderRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Override
    public FolderResponse createFolder(FolderCreateRequest request, String username) {
        // Obtener área
        Area area = areaRepository.findById(request.getAreaId())
                .orElseThrow(() -> new ResourceNotFoundException("Área", "id", request.getAreaId()));

        // Obtener usuario
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", username));

        // Crear carpeta
        Folder folder = new Folder();
        folder.setFolderName(request.getFolderName());
        folder.setArea(area);
        folder.setIsSystemFolder(false);
        folder.setCreatedBy(user);
        folder.setIsActive(true);

        // Si tiene padre, validar y asignar
        if (request.getParentFolderId() != null) {
            Folder parentFolder = folderRepository.findById(request.getParentFolderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Carpeta padre", "id", request.getParentFolderId()));

            // Validar que la carpeta padre pertenezca a la misma área
            if (!parentFolder.getArea().getAreaId().equals(area.getAreaId())) {
                throw new IllegalArgumentException("La carpeta padre debe pertenecer a la misma área");
            }

            folder.setParentFolder(parentFolder);
        }

        Folder savedFolder = folderRepository.save(folder);
        return mapToResponse(savedFolder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FolderTreeResponse> getFolderTree(Long areaId, String username) {
        // Obtener usuario
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", username));

        // Si es admin, puede ver todo
        if (user.getRole().getIsAdmin()) {
            return getFolderTreeByArea(areaId);
        }

        // Verificar si el usuario tiene acceso al área
        boolean hasAccess = false;

        // 1. Verificar si es su área primaria
        if (user.getPrimaryArea().getAreaId().equals(areaId)) {
            hasAccess = true;
        }

        // 2. Verificar permisos adicionales activos y no expirados
        if (!hasAccess) {
            List<UserPermission> permissions = userPermissionRepository
                    .findByUserUserIdAndIsActiveTrue(user.getUserId());

            hasAccess = permissions.stream()
                    .filter(p -> p.getCanView())
                    .filter(p -> p.getArea().getAreaId().equals(areaId))
                    .filter(p -> p.getExpiresAt() == null || LocalDateTime.now().isBefore(p.getExpiresAt()))
                    .findAny()
                    .isPresent();
        }

        // Si no tiene acceso, retornar lista vacía
        if (!hasAccess) {
            return List.of();
        }

        // Si tiene acceso, retornar carpetas del área
        return getFolderTreeByArea(areaId);
    }

    private List<FolderTreeResponse> getFolderTreeByArea(Long areaId) {
        // Obtener carpetas raíz
        List<Folder> rootFolders = folderRepository.findByAreaAreaIdAndParentFolderIsNullAndIsActiveTrue(areaId);

        // Construir árbol recursivamente
        return rootFolders.stream()
                .map(folder -> buildTree(folder, 0))
                .collect(Collectors.toList());
    }

    private FolderTreeResponse buildTree(Folder folder, int level) {
        Long documentCount = documentFolderRepository.countByFolderFolderId(folder.getFolderId());

        FolderTreeResponse node = new FolderTreeResponse(
                folder.getFolderId(),
                folder.getFolderName(),
                folder.getArea().getAreaId(),
                folder.getArea().getAreaName(),
                folder.getIsSystemFolder(),
                folder.getIsActive(),
                level,
                documentCount
        );

        // Obtener subcarpetas y construir hijos recursivamente
        List<Folder> children = folderRepository.findByParentFolderFolderIdAndIsActiveTrue(folder.getFolderId());
        node.setChildren(
                children.stream()
                        .map(child -> buildTree(child, level + 1))
                        .collect(Collectors.toList())
        );

        return node;
    }

    @Override
    @Transactional(readOnly = true)
    public FolderResponse getFolderById(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        return mapToResponse(folder);
    }

    @Override
    @Transactional(readOnly = true)
    public FolderBreadcrumbResponse getFolderBreadcrumb(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        List<FolderBreadcrumbResponse.BreadcrumbItem> breadcrumb = new ArrayList<>();
        buildBreadcrumb(folder, breadcrumb, 0);

        // Invertir para que vaya de raíz a hoja
        java.util.Collections.reverse(breadcrumb);

        return new FolderBreadcrumbResponse(
                folder.getFolderId(),
                folder.getFolderName(),
                breadcrumb
        );
    }

    private void buildBreadcrumb(Folder folder, List<FolderBreadcrumbResponse.BreadcrumbItem> breadcrumb, int level) {
        breadcrumb.add(new FolderBreadcrumbResponse.BreadcrumbItem(
                folder.getFolderId(),
                folder.getFolderName(),
                level
        ));

        if (folder.getParentFolder() != null) {
            buildBreadcrumb(folder.getParentFolder(), breadcrumb, level + 1);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FolderResponse> getSubfolders(Long parentFolderId) {
        List<Folder> subfolders = folderRepository.findByParentFolderFolderIdAndIsActiveTrue(parentFolderId);

        return subfolders.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FolderResponse updateFolder(Long folderId, FolderUpdateRequest request) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        // Validar que no sea carpeta del sistema
        if (folder.getIsSystemFolder()) {
            throw new IllegalStateException("No se puede modificar una carpeta del sistema");
        }

        if (request.getFolderName() != null) {
            folder.setFolderName(request.getFolderName());
        }

        Folder updatedFolder = folderRepository.save(folder);
        return mapToResponse(updatedFolder);
    }

    @Override
    public FolderResponse moveFolder(Long folderId, FolderMoveRequest request) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        // Validar que no sea carpeta del sistema
        if (folder.getIsSystemFolder()) {
            throw new IllegalStateException("No se puede mover una carpeta del sistema");
        }

        // Si se especifica nuevo padre, validar
        if (request.getNewParentFolderId() != null) {
            Folder newParent = folderRepository.findById(request.getNewParentFolderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Carpeta padre", "id", request.getNewParentFolderId()));

            // Validar que no se mueva a sí misma o a uno de sus hijos
            if (isDescendant(folder, newParent)) {
                throw new IllegalArgumentException("No se puede mover una carpeta a una de sus subcarpetas");
            }

            // Validar misma área
            if (!newParent.getArea().getAreaId().equals(folder.getArea().getAreaId())) {
                throw new IllegalArgumentException("La carpeta destino debe pertenecer a la misma área");
            }

            folder.setParentFolder(newParent);
        } else {
            // Mover a la raíz
            folder.setParentFolder(null);
        }

        Folder movedFolder = folderRepository.save(folder);
        return mapToResponse(movedFolder);
    }

    private boolean isDescendant(Folder ancestor, Folder potentialDescendant) {
        Folder current = potentialDescendant;
        while (current != null) {
            if (current.getFolderId().equals(ancestor.getFolderId())) {
                return true;
            }
            current = current.getParentFolder();
        }
        return false;
    }

    @Override
    public FolderResponse toggleFolderStatus(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        folder.setIsActive(!folder.getIsActive());
        Folder updatedFolder = folderRepository.save(folder);

        return mapToResponse(updatedFolder);
    }

    @Override
    public void deleteFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Carpeta", "id", folderId));

        // Validar que no sea carpeta del sistema
        if (folder.getIsSystemFolder()) {
            throw new IllegalStateException("No se puede eliminar una carpeta del sistema");
        }

        // Soft delete
        folder.setIsActive(false);
        folderRepository.save(folder);
    }

    private FolderResponse mapToResponse(Folder folder) {
        FolderResponse response = new FolderResponse();
        response.setFolderId(folder.getFolderId());
        response.setFolderName(folder.getFolderName());
        response.setAreaId(folder.getArea().getAreaId());
        response.setAreaName(folder.getArea().getAreaName());
        response.setIsSystemFolder(folder.getIsSystemFolder());
        response.setIsActive(folder.getIsActive());
        response.setCreatedAt(folder.getCreatedAt());

        if (folder.getParentFolder() != null) {
            response.setParentFolderId(folder.getParentFolder().getFolderId());
            response.setParentFolderName(folder.getParentFolder().getFolderName());
        }

        if (folder.getCreatedBy() != null) {
            response.setCreatedByUsername(folder.getCreatedBy().getUsername());
        }

        // Estadísticas
        response.setTotalSubfolders(folderRepository.countByParentFolderFolderIdAndIsActiveTrue(folder.getFolderId()));
        response.setTotalDocuments(documentFolderRepository.countByFolderFolderId(folder.getFolderId()));

        return response;
    }
}