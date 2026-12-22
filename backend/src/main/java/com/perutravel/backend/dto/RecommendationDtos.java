package com.perutravel.backend.dto;

public class RecommendationDtos {

    public record RecommendationResponse(
            PlaceDtos.PlaceResponse place,
            double score,
            String reason
    ) {}
}
