package com.perutravel.backend.repository;

import com.perutravel.backend.entity.ItineraryItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItineraryItemRepository extends JpaRepository<ItineraryItemEntity, String> {
}
