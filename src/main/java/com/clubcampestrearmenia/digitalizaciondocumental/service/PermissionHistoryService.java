package com.clubcampestrearmenia.digitalizaciondocumental.service;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionAuditResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionHistoryResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;

import java.time.LocalDateTime;
import java.util.List;

public interface PermissionHistoryService {

    // Registrar acción en el historial
    void logPermissionAction(UserPermission permission, String action, String performedBy, String notes);

    // Obtener historial de un usuario
    List<PermissionHistoryResponse> getUserHistory(Long userId);

    // Obtener historial de un área
    List<PermissionHistoryResponse> getAreaHistory(Long areaId);

    // Obtener historial de un permiso específico
    List<PermissionHistoryResponse> getPermissionHistory(Long permissionId);

    // Obtener auditoría completa de un usuario
    PermissionAuditResponse getUserAudit(Long userId);

    // Obtener historial por rango de fechas
    List<PermissionHistoryResponse> getHistoryByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    // Obtener acciones realizadas por un administrador
    List<PermissionHistoryResponse> getActionsByAdmin(String adminUsername);

    // Obtener últimas N acciones
    List<PermissionHistoryResponse> getRecentActions(int limit);
}