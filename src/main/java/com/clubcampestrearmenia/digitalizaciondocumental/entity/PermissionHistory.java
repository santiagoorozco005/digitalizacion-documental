package com.clubcampestrearmenia.digitalizaciondocumental.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "permission_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "permission_id")
    private Long permissionId;  // Referencia al permiso (puede ser null si fue eliminado)

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(name = "area_id", nullable = false)
    private Long areaId;

    @Column(name = "area_name", nullable = false, length = 100)
    private String areaName;

    @Column(name = "action", nullable = false, length = 20)
    private String action;  // GRANTED, UPDATED, REVOKED, EXPIRED

    @Column(name = "can_view")
    private Boolean canView;

    @Column(name = "can_upload")
    private Boolean canUpload;

    @Column(name = "can_create_folders")
    private Boolean canCreateFolders;

    @Column(name = "can_assign_docs")
    private Boolean canAssignDocs;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "performed_by", nullable = false, length = 50)
    private String performedBy;  // Username de quien realizó la acción

    @Column(name = "performed_at", nullable = false, updatable = false)
    private LocalDateTime performedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;  // Notas adicionales sobre el cambio

    @PrePersist
    protected void onCreate() {
        performedAt = LocalDateTime.now();
    }
}