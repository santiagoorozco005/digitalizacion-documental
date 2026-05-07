package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.PermissionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PermissionHistoryRepository extends JpaRepository<PermissionHistory, Long> {

    // Historial de un usuario específico
    List<PermissionHistory> findByUserIdOrderByPerformedAtDesc(Long userId);

    // Historial de un área específica
    List<PermissionHistory> findByAreaIdOrderByPerformedAtDesc(Long areaId);

    // Historial de un permiso específico
    List<PermissionHistory> findByPermissionIdOrderByPerformedAtDesc(Long permissionId);

    // Historial por tipo de acción
    List<PermissionHistory> findByActionOrderByPerformedAtDesc(String action);

    // Historial por rango de fechas
    @Query("SELECT ph FROM PermissionHistory ph WHERE ph.performedAt BETWEEN :startDate AND :endDate ORDER BY ph.performedAt DESC")
    List<PermissionHistory> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    // Historial de un usuario en un área específica
    @Query("SELECT ph FROM PermissionHistory ph WHERE ph.userId = :userId AND ph.areaId = :areaId ORDER BY ph.performedAt DESC")
    List<PermissionHistory> findByUserAndArea(@Param("userId") Long userId,
                                              @Param("areaId") Long areaId);

    // Acciones realizadas por un administrador
    List<PermissionHistory> findByPerformedByOrderByPerformedAtDesc(String performedBy);

    // Contar acciones por tipo en un período
    @Query("SELECT ph.action, COUNT(ph) FROM PermissionHistory ph WHERE ph.performedAt BETWEEN :startDate AND :endDate GROUP BY ph.action")
    List<Object[]> countActionsByTypeInPeriod(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    // Últimas N acciones
    @Query("SELECT ph FROM PermissionHistory ph ORDER BY ph.performedAt DESC")
    List<PermissionHistory> findTopNRecentActions(@Param("limit") int limit);
}