package com.perutravel.backend.service;

import com.perutravel.backend.dto.PlaceDtos.PlaceResponse;
import com.perutravel.backend.dto.RecommendationDtos.RecommendationResponse;
import com.perutravel.backend.entity.FavoriteEntity;
import com.perutravel.backend.entity.PlaceEntity;
import com.perutravel.backend.repository.FavoriteRepository;
import com.perutravel.backend.repository.PlaceRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final PlaceRepository placeRepository;
    private final FavoriteRepository favoriteRepository;
    private final PlaceService placeService;
    private final CurrentUserService currentUserService;

    public RecommendationService(
            PlaceRepository placeRepository,
            FavoriteRepository favoriteRepository,
            PlaceService placeService,
            CurrentUserService currentUserService
    ) {
        this.placeRepository = placeRepository;
        this.favoriteRepository = favoriteRepository;
        this.placeService = placeService;
        this.currentUserService = currentUserService;
    }

    public List<RecommendationResponse> getRecommendations(Double lat, Double lng, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        List<PlaceEntity> allPlaces = placeRepository.findAll();

        Set<String> favIds = currentUserService.getOptionalCurrentUser()
                .map(u -> favoriteRepository.findByUserId(u.getId()).stream()
                        .map(FavoriteEntity::getPlaceId)
                        .collect(Collectors.toSet()))
                .orElse(Set.of());

        Set<String> favCategories = allPlaces.stream()
                .filter(p -> favIds.contains(p.getId()))
                .map(PlaceEntity::getCategory)
                .collect(Collectors.toSet());

        return allPlaces.stream()
                .filter(p -> !favIds.contains(p.getId()))
                .map(p -> scorePlace(p, favCategories, lat, lng))
                .sorted(Comparator.comparing(RecommendationResponse::score).reversed())
                .limit(safeLimit)
                .toList();
    }

    private RecommendationResponse scorePlace(PlaceEntity p, Set<String> favCategories, Double lat, Double lng) {
        PlaceResponse dto = placeService.toResponse(p, false, lat, lng);
        double score = p.getPopularityScore() * 0.4 + dto.averageRating() * 12.0;
        List<String> reasons = new ArrayList<>();

        if (favCategories.contains(p.getCategory())) {
            score += 35.0;
            reasons.add("Coincide con tus favoritos de " + p.getCategory().toLowerCase());
        }
        if (dto.distanceKm() != null && dto.distanceKm() <= 25.0) {
            score += 30.0 - dto.distanceKm();
            reasons.add("Está cerca de tu ubicación (" + dto.distanceKm() + " km)");
        } else if (dto.distanceKm() != null && dto.distanceKm() <= 80.0) {
            score += 12.0;
            reasons.add("Accesible desde tu zona (" + dto.distanceKm() + " km)");
        }
        if (dto.averageRating() >= 4.5 && dto.reviewCount() > 0) {
            reasons.add("Muy bien valorado (" + dto.averageRating() + "★)");
        }
        if (p.getRegion().equalsIgnoreCase("Puno")) {
            score += 8.0;
            if (reasons.isEmpty()) {
                reasons.add("Destacado en Puno");
            }
        }
        if (reasons.isEmpty()) {
            reasons.add("Popular entre los viajeros");
        }

        double roundedScore = Math.round(score * 10.0) / 10.0;
        return new RecommendationResponse(dto, roundedScore, String.join(" · ", reasons));
    }
}
