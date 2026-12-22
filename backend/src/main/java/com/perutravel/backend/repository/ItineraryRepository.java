package com.perutravel.backend.repository;

import com.perutravel.backend.entity.ItineraryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItineraryRepository extends JpaRepository<ItineraryEntity, String> {
    List<ItineraryEntity> findByUserIdOrderByStartDateIsoAsc(String userId);
}
