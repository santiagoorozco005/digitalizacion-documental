package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {

    // Obtener permisos de un usuario
    List<UserPermission> findByUserUserId(Long userId);

    // Obtener permisos activos de un usuario
    List<UserPermission> findByUserUserIdAndIsActiveTrue(Long userId);

    // Obtener permisos vigentes (activos y no expirados)
    @Query("SELECT up FROM UserPermission up WHERE up.user.userId = :userId " +
            "AND up.isActive = true " +
            "AND (up.expiresAt IS NULL OR up.expiresAt > :now)")
    List<UserPermission> findValidPermissionsByUserId(@Param("userId") Long userId,
                                                      @Param("now") LocalDateTime now);

    // Buscar permiso específico de usuario en área
    Optional<UserPermission> findByUserUserIdAndAreaAreaId(Long userId, Long areaId);

    // Contar permisos temporales que expiran pronto
    @Query("SELECT COUNT(up) FROM UserPermission up WHERE up.isActive = true " +
            "AND up.expiresAt IS NOT NULL " +
            "AND up.expiresAt BETWEEN :now AND :endDate")
    Long countExpiringPermissions(@Param("now") LocalDateTime now,
                                  @Param("endDate") LocalDateTime endDate);

    // Obtener permisos que expiran en los próximos días
    @Query("SELECT up FROM UserPermission up WHERE up.isActive = true " +
            "AND up.expiresAt IS NOT NULL " +
            "AND up.expiresAt BETWEEN :now AND :endDate")
    List<UserPermission> findExpiringPermissions(@Param("now") LocalDateTime now,
                                                 @Param("endDate") LocalDateTime endDate);
}