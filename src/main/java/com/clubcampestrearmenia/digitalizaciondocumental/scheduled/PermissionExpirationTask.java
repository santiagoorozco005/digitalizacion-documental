package com.clubcampestrearmenia.digitalizaciondocumental.scheduled;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.FolderPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.FolderPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.repository.UserPermissionRepository;
import com.clubcampestrearmenia.digitalizaciondocumental.service.PermissionHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class PermissionExpirationTask {

    @Autowired
    private UserPermissionRepository permissionRepository;

    @Autowired
    private PermissionHistoryService historyService;

    @Autowired
    private FolderPermissionRepository folderPermissionRepository;

    // Ejecutar todos los días a las 2:30 AM
    @Scheduled(cron = "0 30 2 * * ?")
    @Transactional
    public void checkExpiredFolderPermissions() {
        System.out.println("🔍 Verificando permisos de carpeta expirados...");

        List<FolderPermission> allPermissions = folderPermissionRepository.findAll();
        LocalDateTime now = LocalDateTime.now();
        int expired = 0;

        for (FolderPermission permission : allPermissions) {
            if (permission.getIsActive() &&
                    permission.getExpiresAt() != null &&
                    now.isAfter(permission.getExpiresAt())) {

                permission.setIsActive(false);
                folderPermissionRepository.save(permission);
                expired++;
            }
        }

        System.out.println("✅ Tarea completada. Permisos de carpeta expirados: " + expired);
    }

    // Ejecutar todos los días a las 2:00 AM
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void checkExpiredPermissions() {
        System.out.println("Verificando permisos expirados...");

        List<UserPermission> allPermissions = permissionRepository.findAll();
        LocalDateTime now = LocalDateTime.now();
        int expired = 0;

        for (UserPermission permission : allPermissions) {
            if (permission.getIsActive() &&
                    permission.getExpiresAt() != null &&
                    now.isAfter(permission.getExpiresAt())) {

                permission.setIsActive(false);
                permissionRepository.save(permission);

                // Registrar en historial
                historyService.logPermissionAction(
                        permission,
                        "EXPIRED",
                        "SYSTEM",
                        "Permiso expirado automáticamente"
                );

                expired++;
            }
        }

        System.out.println("Tarea completada. Permisos expirados: " + expired);
    }
}