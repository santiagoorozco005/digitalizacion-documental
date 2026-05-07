package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import com.clubcampestrearmenia.digitalizaciondocumental.entity.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FolderRepository extends JpaRepository<Folder, Long> {

    // Carpetas raíz de un área (activas)
    List<Folder> findByAreaAreaIdAndParentFolderIsNullAndIsActiveTrue(Long areaId);

    // Todas las carpetas raíz de un área (incluye inactivas)
    List<Folder> findByAreaAreaIdAndParentFolderIsNull(Long areaId);

    // Subcarpetas de una carpeta padre (activas)
    List<Folder> findByParentFolderFolderIdAndIsActiveTrue(Long parentFolderId);

    // Todas las subcarpetas de una carpeta padre
    List<Folder> findByParentFolderFolderId(Long parentFolderId);

    // Todas las carpetas de un área (activas)
    @Query("SELECT f FROM Folder f WHERE f.area.areaId = :areaId AND f.isActive = true")
    List<Folder> findAllByAreaId(@Param("areaId") Long areaId);

    // Contar carpetas de un área
    Long countByAreaAndIsActiveTrue(Area area);

    // Contar subcarpetas de una carpeta
    Long countByParentFolderFolderIdAndIsActiveTrue(Long parentFolderId);
}