package com.perutravel.backend.controller;

import com.perutravel.backend.dto.RecommendationDtos.RecommendationResponse;
import com.perutravel.backend.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public ResponseEntity<List<RecommendationResponse>> list(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(defaultValue = "6") int limit
    ) {
        return ResponseEntity.ok(recommendationService.getRecommendations(lat, lng, limit));
    }
}
