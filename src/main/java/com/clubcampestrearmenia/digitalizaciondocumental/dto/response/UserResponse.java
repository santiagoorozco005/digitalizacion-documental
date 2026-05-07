package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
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
    private Integer totalPermissions;  // Cantidad de permisos adicionales
}