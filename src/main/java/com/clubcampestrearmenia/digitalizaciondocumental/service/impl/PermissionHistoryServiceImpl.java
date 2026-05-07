package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionAuditResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionHistoryResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.PermissionHistory;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.PermissionHistoryRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.PermissionHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PermissionHistoryServiceImpl implements PermissionHistoryService {

    @Autowired
    private PermissionHistoryRepository historyRepository;

    @Override
    public void logPermissionAction(UserPermission permission, String action, String performedBy, String notes) {
        PermissionHistory history = new PermissionHistory();
        history.setPermissionId(permission.getPermissionId());
        history.setUserId(permission.getUser().getUserId());
        history.setUsername(permission.getUser().getUsername());
        history.setAreaId(permission.getArea().getAreaId());
        history.setAreaName(permission.getArea().getAreaName());
        history.setAction(action);
        history.setCanView(permission.getCanView());
        history.setCanUpload(permission.getCanUpload());
        history.setCanCreateFolders(permission.getCanCreateFolders());
        history.setCanAssignDocs(permission.getCanAssignDocs());
        history.setExpiresAt(permission.getExpiresAt());
        history.setPerformedBy(performedBy);
        history.setNotes(notes);

        historyRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionHistoryResponse> getUserHistory(Long userId) {
        return historyRepository.findByUserIdOrderByPerformedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionHistoryResponse> getAreaHistory(Long areaId) {
        return historyRepository.findByAreaIdOrderByPerformedAtDesc(areaId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionHistoryResponse> getPermissionHistory(Long permissionId) {
        return historyRepository.findByPermissionIdOrderByPerformedAtDesc(permissionId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionAuditResponse getUserAudit(Long userId) {
        List<PermissionHistory> history = historyRepository.findByUserIdOrderByPerformedAtDesc(userId);

        PermissionAuditResponse audit = new PermissionAuditResponse();
        audit.setUserId(userId);

        if (!history.isEmpty()) {
            audit.setUsername(history.get(0).getUsername());
        }

        audit.setTotalChanges((long) history.size());
        audit.setPermissionsGranted(history.stream().filter(h -> "GRANTED".equals(h.getAction())).count());
        audit.setPermissionsRevoked(history.stream().filter(h -> "REVOKED".equals(h.getAction())).count());
        audit.setPermissionsUpdated(history.stream().filter(h -> "UPDATED".equals(h.getAction())).count());

        audit.setHistory(history.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList()));

        return audit;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionHistoryResponse> getHistoryByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return historyRepository.findByDateRange(startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionHistoryResponse> getActionsByAdmin(String adminUsername) {
        return historyRepository.findByPerformedByOrderByPerformedAtDesc(adminUsername)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionHistoryResponse> getRecentActions(int limit) {
        return historyRepository.findAll()
                .stream()
                .sorted((a, b) -> b.getPerformedAt().compareTo(a.getPerformedAt()))
                .limit(limit)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Método auxiliar de mapeo
    private PermissionHistoryResponse mapToResponse(PermissionHistory history) {
        PermissionHistoryResponse response = new PermissionHistoryResponse();
        response.setHistoryId(history.getHistoryId());
        response.setPermissionId(history.getPermissionId());
        response.setUserId(history.getUserId());
        response.setUsername(history.getUsername());
        response.setAreaId(history.getAreaId());
        response.setAreaName(history.getAreaName());
        response.setAction(history.getAction());
        response.setCanView(history.getCanView());
        response.setCanUpload(history.getCanUpload());
        response.setCanCreateFolders(history.getCanCreateFolders());
        response.setCanAssignDocs(history.getCanAssignDocs());
        response.setExpiresAt(history.getExpiresAt());
        response.setPerformedBy(history.getPerformedBy());
        response.setPerformedAt(history.getPerformedAt());
        response.setNotes(history.getNotes());
        return response;
    }
}