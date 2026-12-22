package com.perutravel.backend.repository;

import com.perutravel.backend.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewEntity, String> {
    List<ReviewEntity> findByPlaceIdOrderByCreatedAtIsoDesc(String placeId);
    Optional<ReviewEntity> findByPlaceIdAndUserId(String placeId, String userId);
    boolean existsByPlaceIdAndUserId(String placeId, String userId);
}
