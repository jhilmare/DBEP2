package com.perutravel.backend.controller;

import com.perutravel.backend.dto.PlaceDtos.*;
import com.perutravel.backend.service.PlaceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping
    public ResponseEntity<List<PlaceResponse>> list(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ) {
        return ResponseEntity.ok(placeService.searchPlaces(region, category, query, lat, lng));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<PlaceResponse>> nearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "25") double radiusKm
    ) {
        return ResponseEntity.ok(placeService.findNearby(lat, lng, radiusKm));
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<PlaceResponse>> favorites() {
        return ResponseEntity.ok(placeService.getFavorites());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaceResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(placeService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlaceResponse> create(@Valid @RequestBody PlaceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(placeService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlaceResponse> update(
            @PathVariable String id,
            @Valid @RequestBody PlaceRequest request
    ) {
        return ResponseEntity.ok(placeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        placeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<Void> addFavorite(@PathVariable String id) {
        placeService.addFavorite(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/favorite")
    public ResponseEntity<Void> removeFavorite(@PathVariable String id) {
        placeService.removeFavorite(id);
        return ResponseEntity.noContent().build();
    }
}
