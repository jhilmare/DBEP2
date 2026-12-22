package com.perutravel.backend.repository;

import com.perutravel.backend.entity.PlaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaceRepository extends JpaRepository<PlaceEntity, String> {
    List<PlaceEntity> findByRegionIgnoreCase(String region);
    List<PlaceEntity> findByCategoryIgnoreCase(String category);
}
