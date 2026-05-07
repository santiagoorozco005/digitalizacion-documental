package com.clubcampestrearmenia.digitalizaciondocumental.repository;

import com.clubcampestrearmenia.digitalizaciondocumental.entity.Area;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AreaRepository extends JpaRepository<Area, Long> {
    Optional<Area> findByAreaName(String areaName);
    List<Area> findByIsActiveTrue();
}
