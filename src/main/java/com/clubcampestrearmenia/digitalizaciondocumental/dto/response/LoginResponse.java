package com.clubcampestrearmenia.digitalizaciondocumental.dto.response;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private Long userId;
    private String username;
    private String fullName;
    private Long roleId;
    private String roleName;
    private Boolean isAdmin;
    private Long primaryAreaId;
    private String primaryAreaName;

    public LoginResponse(String token, Long userId, String username, String fullName,
                         Long roleId, String roleName, Boolean isAdmin,
                         Long primaryAreaId, String primaryAreaName) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.roleId = roleId;
        this.roleName = roleName;
        this.isAdmin = isAdmin;
        this.primaryAreaId = primaryAreaId;
        this.primaryAreaName = primaryAreaName;
    }
}