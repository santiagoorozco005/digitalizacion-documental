package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailResponse {
    private Long userId;
    private String username;
    private String fullName;
    private Long primaryAreaId;
    private String primaryAreaName;
    private Long roleId;
    private String roleName;
    private Boolean isAdmin;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private List<PermissionResponse> permissions;  // Permisos adicionales
}