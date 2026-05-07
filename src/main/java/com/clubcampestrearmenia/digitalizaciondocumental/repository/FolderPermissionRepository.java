package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.FolderPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FolderPermissionRepository extends JpaRepository<FolderPermission, Long> {

    // Buscar permiso específico de usuario en carpeta
    Optional<FolderPermission> findByFolderFolderIdAndUserUserId(Long folderId, Long userId);

    // Todos los permisos de un usuario
    List<FolderPermission> findByUserUserId(Long userId);

    // Permisos activos de un usuario
    List<FolderPermission> findByUserUserIdAndIsActiveTrue(Long userId);

    // Todos los permisos de una carpeta
    List<FolderPermission> findByFolderFolderId(Long folderId);

    // Permisos activos de una carpeta
    List<FolderPermission> findByFolderFolderIdAndIsActiveTrue(Long folderId);

    // Permisos vigentes (activos y no expirados)
    @Query("SELECT fp FROM FolderPermission fp WHERE fp.user.userId = :userId " +
            "AND fp.isActive = true " +
            "AND (fp.expiresAt IS NULL OR fp.expiresAt > :now)")
    List<FolderPermission> findValidPermissionsByUserId(@Param("userId") Long userId,
                                                        @Param("now") LocalDateTime now);

    // Verificar si usuario tiene permiso específico en carpeta
    @Query("SELECT fp FROM FolderPermission fp WHERE fp.folder.folderId = :folderId " +
            "AND fp.user.userId = :userId AND fp.isActive = true " +
            "AND (fp.expiresAt IS NULL OR fp.expiresAt > :now)")
    Optional<FolderPermission> findValidPermission(@Param("folderId") Long folderId,
                                                   @Param("userId") Long userId,
                                                   @Param("now") LocalDateTime now);

    // Permisos que expiran pronto
    @Query("SELECT fp FROM FolderPermission fp WHERE fp.isActive = true " +
            "AND fp.expiresAt IS NOT NULL " +
            "AND fp.expiresAt BETWEEN :now AND :endDate")
    List<FolderPermission> findExpiringPermissions(@Param("now") LocalDateTime now,
                                                   @Param("endDate") LocalDateTime endDate);
}