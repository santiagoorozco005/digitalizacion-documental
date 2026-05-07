package com.clubcampestrearmenia.digitalizaciondocumental.controller;

import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionAuditResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.dto.response.PermissionHistoryResponse;
import com.clubcampestrearmenia.digitalizaciondocumental.service.PermissionHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/history/permissions")
public class PermissionHistoryController {

    @Autowired
    private PermissionHistoryService historyService;

    // Obtener historial de un usuario
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionHistoryResponse>> getUserHistory(@PathVariable Long userId) {
        List<PermissionHistoryResponse> history = historyService.getUserHistory(userId);
        return ResponseEntity.ok(history);
    }

    // Obtener auditoría completa de un usuario
    @GetMapping("/user/{userId}/audit")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<PermissionAuditResponse> getUserAudit(@PathVariable Long userId) {
        PermissionAuditResponse audit = historyService.getUserAudit(userId);
        return ResponseEntity.ok(audit);
    }

    // Obtener historial de un área
    @GetMapping("/area/{areaId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionHistoryResponse>> getAreaHistory(@PathVariable Long areaId) {
        List<PermissionHistoryResponse> history = historyService.getAreaHistory(areaId);
        return ResponseEntity.ok(history);
    }

    // Obtener historial de un permiso específico
    @GetMapping("/permission/{permissionId}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionHistoryResponse>> getPermissionHistory(@PathVariable Long permissionId) {
        List<PermissionHistoryResponse> history = historyService.getPermissionHistory(permissionId);
        return ResponseEntity.ok(history);
    }

    // Obtener historial por rango de fechas
    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionHistoryResponse>> getHistoryByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        List<PermissionHistoryResponse> history = historyService.getHistoryByDateRange(startDate, endDate);
        return ResponseEntity.ok(history);
    }

    // Obtener acciones realizadas por un administrador
    @GetMapping("/admin/{adminUsername}")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionHistoryResponse>> getActionsByAdmin(@PathVariable String adminUsername) {
        List<PermissionHistoryResponse> history = historyService.getActionsByAdmin(adminUsername);
        return ResponseEntity.ok(history);
    }

    // Obtener últimas N acciones
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ROLE_ADMINISTRADOR CLUB')")
    public ResponseEntity<List<PermissionHistoryResponse>> getRecentActions(
            @RequestParam(defaultValue = "50") int limit) {

        List<PermissionHistoryResponse> history = historyService.getRecentActions(limit);
        return ResponseEntity.ok(history);
    }
}
