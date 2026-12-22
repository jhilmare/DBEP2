package com.perutravel.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class PlaceDtos {

    public record PlaceRequest(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 150)
            String name,
            @NotBlank(message = "La región es obligatoria.")
            @Size(max = 80)
            String region,
            @NotBlank(message = "La categoría es obligatoria.")
            @Size(max = 40)
            String category,
            @NotBlank(message = "El resumen es obligatorio.")
            @Size(max = 400)
            String summary,
            @NotBlank(message = "La descripción es obligatoria.")
            @Size(max = 2000)
            String description,
            @PositiveOrZero
            int altitudeMeters,
            @NotBlank
            String bestSeason,
            String address,
            double latitude,
            double longitude,
            String photoUrl
    ) {}

    public record PlaceResponse(
            String id,
            String name,
            String region,
            String category,
            String summary,
            String description,
            int altitudeMeters,
            String bestSeason,
            String address,
            double latitude,
            double longitude,
            String photoUrl,
            int popularityScore,
            double averageRating,
            long reviewCount,
            boolean isFavorite,
            Double distanceKm,
            boolean isDemoData
    ) {}
}
