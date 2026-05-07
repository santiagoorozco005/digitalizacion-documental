package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionAuditResponse {
    private Long userId;
    private String username;
    private Long totalChanges;
    private Long permissionsGranted;
    private Long permissionsRevoked;
    private Long permissionsUpdated;
    private List<PermissionHistoryResponse> history;
}