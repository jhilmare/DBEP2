package com.perutravel.backend.service;

import com.perutravel.backend.dto.BusinessDtos.*;
import com.perutravel.backend.entity.BusinessCategory;
import com.perutravel.backend.entity.BusinessEntity;
import com.perutravel.backend.entity.Role;
import com.perutravel.backend.entity.UserEntity;
import com.perutravel.backend.exception.CustomExceptions;
import com.perutravel.backend.repository.BusinessRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final CurrentUserService currentUserService;

    public BusinessService(BusinessRepository businessRepository, CurrentUserService currentUserService) {
        this.businessRepository = businessRepository;
        this.currentUserService = currentUserService;
    }

    public List<BusinessResponse> search(BusinessCategory category, String region, String query, Double lat, Double lng) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return businessRepository.findAll().stream()
                .filter(b -> category == null || b.getCategory() == category)
                .filter(b -> region == null || region.isBlank() || b.getRegion().equalsIgnoreCase(region.trim()))
                .filter(b -> q.isEmpty()
                        || b.getName().toLowerCase().contains(q)
                        || b.getDescription().toLowerCase().contains(q)
                        || b.getAddress().toLowerCase().contains(q))
                .map(b -> toResponse(b, lat, lng))
                .sorted(lat != null && lng != null
                        ? Comparator.comparing(BusinessResponse::distanceKm)
                        : Comparator.comparing(BusinessResponse::name))
                .toList();
    }

    public List<BusinessResponse> findNearby(double lat, double lng, double radiusKm) {
        if (radiusKm <= 0) {
            throw new CustomExceptions.BadRequestException("El radio debe ser mayor a 0 km.");
        }
        return businessRepository.findAll().stream()
                .map(b -> toResponse(b, lat, lng))
                .filter(b -> b.distanceKm() != null && b.distanceKm() <= radiusKm)
                .sorted(Comparator.comparing(BusinessResponse::distanceKm))
                .toList();
    }

    public BusinessResponse getById(String id) {
        BusinessEntity b = businessRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Negocio turístico no encontrado."));
        return toResponse(b, null, null);
    }

    @Transactional
    public BusinessResponse create(BusinessRequest req) {
        UserEntity user = currentUserService.requireCurrentUser();
        BusinessEntity b = new BusinessEntity();
        b.setId("biz-" + UUID.randomUUID().toString().substring(0, 8));
        applyRequest(b, req);
        b.setOwnerId(user.getId());
        b.setCreatedAt(Instant.now());
        return toResponse(businessRepository.save(b), null, null);
    }

    @Transactional
    public BusinessResponse update(String id, BusinessRequest req) {
        UserEntity user = currentUserService.requireCurrentUser();
        BusinessEntity b = businessRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Negocio turístico no encontrado."));
        assertCanManage(user, b);
        applyRequest(b, req);
        return toResponse(businessRepository.save(b), null, null);
    }

    @Transactional
    public void delete(String id) {
        UserEntity user = currentUserService.requireCurrentUser();
        BusinessEntity b = businessRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Negocio turístico no encontrado."));
        assertCanManage(user, b);
        businessRepository.delete(b);
    }

    private void assertCanManage(UserEntity user, BusinessEntity business) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isOwner = user.getRole() == Role.BUSINESS_OWNER && user.getId().equals(business.getOwnerId());
        if (!isAdmin && !isOwner) {
            throw new CustomExceptions.ForbiddenException("Solo el propietario del negocio o un administrador puede modificarlo.");
        }
    }

    private void applyRequest(BusinessEntity b, BusinessRequest req) {
        b.setName(req.name().trim());
        b.setDescription(req.description().trim());
        b.setCategory(req.category());
        b.setRegion(req.region().trim());
        b.setAddress(req.address().trim());
        b.setSchedule(req.schedule().trim());
        b.setContactPhone(req.contactPhone() == null ? null : req.contactPhone().trim());
        b.setContactEmail(req.contactEmail() == null ? null : req.contactEmail().trim());
        b.setLatitude(req.latitude());
        b.setLongitude(req.longitude());
        b.setPhotoUrl(req.photoUrl() == null || req.photoUrl().isBlank() ? null : req.photoUrl().trim());
    }

    private BusinessResponse toResponse(BusinessEntity b, Double lat, Double lng) {
        Double dist = (lat != null && lng != null)
                ? GeoUtils.distanceKm(lat, lng, b.getLatitude(), b.getLongitude())
                : null;
        return new BusinessResponse(
                b.getId(), b.getName(), b.getDescription(), b.getCategory(), b.getRegion(),
                b.getAddress(), b.getSchedule(), b.getContactPhone(), b.getContactEmail(),
                b.getLatitude(), b.getLongitude(), b.getPhotoUrl(), b.getOwnerId(), dist
        );
    }
}
