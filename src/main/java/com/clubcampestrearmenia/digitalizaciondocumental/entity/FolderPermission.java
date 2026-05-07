package com.clubcampestrearmenia.digitalizaciondocumental.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "folder_permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "folder_permission_id")
    private Long folderPermissionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id", nullable = false)
    private Folder folder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "can_view", nullable = false)
    private Boolean canView = false;

    @Column(name = "can_upload", nullable = false)
    private Boolean canUpload = false;

    @Column(name = "can_create_subfolders", nullable = false)
    private Boolean canCreateSubfolders = false;

    @Column(name = "can_delete", nullable = false)
    private Boolean canDelete = false;

    @Column(name = "inherit_from_parent", nullable = false)
    private Boolean inheritFromParent = true;  // Si hereda permisos de carpeta padre

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "granted_by", nullable = false)
    private User grantedBy;

    @Column(name = "granted_at", nullable = false, updatable = false)
    private LocalDateTime grantedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @PrePersist
    protected void onCreate() {
        grantedAt = LocalDateTime.now();
    }

    // Verificar si el permiso está vigente
    public boolean isValid() {
        if (!isActive) return false;
        if (expiresAt == null) return true;
        return LocalDateTime.now().isBefore(expiresAt);
    }
}