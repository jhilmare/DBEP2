package com.perutravel.backend.repository;

import com.perutravel.backend.entity.BusinessCategory;
import com.perutravel.backend.entity.BusinessEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessRepository extends JpaRepository<BusinessEntity, String> {
    List<BusinessEntity> findByCategory(BusinessCategory category);
    List<BusinessEntity> findByRegionIgnoreCase(String region);
    List<BusinessEntity> findByOwnerId(String ownerId);
}
