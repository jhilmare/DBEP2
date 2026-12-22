package com.perutravel.backend.service;

import com.perutravel.backend.dto.PlaceDtos.*;
import com.perutravel.backend.entity.FavoriteEntity;
import com.perutravel.backend.entity.PlaceEntity;
import com.perutravel.backend.entity.ReviewEntity;
import com.perutravel.backend.entity.UserEntity;
import com.perutravel.backend.exception.CustomExceptions;
import com.perutravel.backend.repository.FavoriteRepository;
import com.perutravel.backend.repository.PlaceRepository;
import com.perutravel.backend.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteRepository favoriteRepository;
    private final CurrentUserService currentUserService;

    public PlaceService(
            PlaceRepository placeRepository,
            ReviewRepository reviewRepository,
            FavoriteRepository favoriteRepository,
            CurrentUserService currentUserService
    ) {
        this.placeRepository = placeRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteRepository = favoriteRepository;
        this.currentUserService = currentUserService;
    }

    public List<PlaceResponse> searchPlaces(String region, String category, String query, Double lat, Double lng) {
        Set<String> favIds = currentFavoriteIds();
        String q = query == null ? "" : query.trim().toLowerCase();

        return placeRepository.findAll().stream()
                .filter(p -> region == null || region.isBlank() || p.getRegion().equalsIgnoreCase(region.trim()))
                .filter(p -> category == null || category.isBlank() || p.getCategory().equalsIgnoreCase(category.trim()))
                .filter(p -> q.isEmpty()
                        || p.getName().toLowerCase().contains(q)
                        || p.getRegion().toLowerCase().contains(q)
                        || p.getSummary().toLowerCase().contains(q))
                .map(p -> toResponse(p, favIds.contains(p.getId()), lat, lng))
                .sorted(Comparator.comparing(PlaceResponse::popularityScore).reversed())
                .toList();
    }

    public List<PlaceResponse> findNearby(double lat, double lng, double radiusKm) {
        if (radiusKm <= 0) {
            throw new CustomExceptions.BadRequestException("El radio debe ser mayor a 0 km.");
        }
        Set<String> favIds = currentFavoriteIds();
        return placeRepository.findAll().stream()
                .map(p -> toResponse(p, favIds.contains(p.getId()), lat, lng))
                .filter(p -> p.distanceKm() != null && p.distanceKm() <= radiusKm)
                .sorted(Comparator.comparing(PlaceResponse::distanceKm))
                .toList();
    }

    public PlaceResponse getById(String id) {
        PlaceEntity place = placeRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Lugar turístico no encontrado."));
        Set<String> favIds = currentFavoriteIds();
        return toResponse(place, favIds.contains(place.getId()), null, null);
    }

    @Transactional
    public PlaceResponse create(PlaceRequest req) {
        PlaceEntity p = new PlaceEntity();
        p.setId(slugify(req.name()) + "-" + UUID.randomUUID().toString().substring(0, 4));
        applyRequest(p, req);
        p.setDemoData(false);
        return toResponse(placeRepository.save(p), false, null, null);
    }

    @Transactional
    public PlaceResponse update(String id, PlaceRequest req) {
        PlaceEntity p = placeRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Lugar turístico no encontrado."));
        applyRequest(p, req);
        return toResponse(placeRepository.save(p), currentFavoriteIds().contains(id), null, null);
    }

    @Transactional
    public void delete(String id) {
        if (!placeRepository.existsById(id)) {
            throw new CustomExceptions.ResourceNotFoundException("Lugar turístico no encontrado.");
        }
        placeRepository.deleteById(id);
    }

    public List<PlaceResponse> getFavorites() {
        UserEntity user = currentUserService.requireCurrentUser();
        Set<String> favIds = favoriteRepository.findByUserId(user.getId()).stream()
                .map(FavoriteEntity::getPlaceId)
                .collect(Collectors.toSet());
        return placeRepository.findAllById(favIds).stream()
                .map(p -> toResponse(p, true, null, null))
                .toList();
    }

    @Transactional
    public void addFavorite(String placeId) {
        UserEntity user = currentUserService.requireCurrentUser();
        if (!placeRepository.existsById(placeId)) {
            throw new CustomExceptions.ResourceNotFoundException("Lugar turístico no encontrado.");
        }
        if (!favoriteRepository.existsByUserIdAndPlaceId(user.getId(), placeId)) {
            favoriteRepository.save(new FavoriteEntity("fav-" + UUID.randomUUID().toString().substring(0, 8), user.getId(), placeId));
        }
    }

    @Transactional
    public void removeFavorite(String placeId) {
        UserEntity user = currentUserService.requireCurrentUser();
        favoriteRepository.findByUserIdAndPlaceId(user.getId(), placeId)
                .ifPresent(favoriteRepository::delete);
    }

    private void applyRequest(PlaceEntity p, PlaceRequest req) {
        p.setName(req.name().trim());
        p.setRegion(req.region().trim());
        p.setCategory(req.category().trim().toUpperCase());
        p.setSummary(req.summary().trim());
        p.setDescription(req.description().trim());
        p.setAltitudeMeters(req.altitudeMeters());
        p.setBestSeason(req.bestSeason().trim());
        p.setAddress(req.address() == null ? null : req.address().trim());
        p.setLatitude(req.latitude());
        p.setLongitude(req.longitude());
        p.setPhotoUrl(req.photoUrl() == null || req.photoUrl().isBlank() ? null : req.photoUrl().trim());
    }

    public PlaceResponse toResponse(PlaceEntity p, boolean isFavorite, Double lat, Double lng) {
        List<ReviewEntity> reviews = reviewRepository.findByPlaceIdOrderByCreatedAtIsoDesc(p.getId());
        double avg = reviews.isEmpty() ? 0.0
                : Math.round(reviews.stream().mapToInt(ReviewEntity::getRating).average().orElse(0.0) * 10.0) / 10.0;
        Double dist = (lat != null && lng != null)
                ? GeoUtils.distanceKm(lat, lng, p.getLatitude(), p.getLongitude())
                : null;
        return new PlaceResponse(
                p.getId(), p.getName(), p.getRegion(), p.getCategory(),
                p.getSummary(), p.getDescription(), p.getAltitudeMeters(), p.getBestSeason(),
                p.getAddress(), p.getLatitude(), p.getLongitude(), p.getPhotoUrl(),
                p.getPopularityScore(), avg, reviews.size(), isFavorite, dist, p.isDemoData()
        );
    }

    private Set<String> currentFavoriteIds() {
        return currentUserService.getOptionalCurrentUser()
                .map(u -> favoriteRepository.findByUserId(u.getId()).stream()
                        .map(FavoriteEntity::getPlaceId)
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    private String slugify(String input) {
        return input.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
