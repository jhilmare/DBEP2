package com.perutravel.backend.repository;

import com.perutravel.backend.entity.FavoriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<FavoriteEntity, String> {
    List<FavoriteEntity> findByUserId(String userId);
    Optional<FavoriteEntity> findByUserIdAndPlaceId(String userId, String placeId);
    boolean existsByUserIdAndPlaceId(String userId, String placeId);
}
