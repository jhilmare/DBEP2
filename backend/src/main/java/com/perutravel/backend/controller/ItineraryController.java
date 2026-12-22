package com.perutravel.backend.controller;

import com.perutravel.backend.dto.ItineraryDtos.*;
import com.perutravel.backend.service.ItineraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/itineraries")
@PreAuthorize("hasAnyRole('USER', 'BUSINESS_OWNER', 'ADMIN')")
public class ItineraryController {

    private final ItineraryService itineraryService;

    public ItineraryController(ItineraryService itineraryService) {
        this.itineraryService = itineraryService;
    }

    @GetMapping
    public ResponseEntity<List<ItineraryResponse>> listMine() {
        return ResponseEntity.ok(itineraryService.listMine());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItineraryResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(itineraryService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ItineraryResponse> create(@Valid @RequestBody ItineraryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itineraryService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItineraryResponse> update(
            @PathVariable String id,
            @Valid @RequestBody ItineraryRequest request
    ) {
        return ResponseEntity.ok(itineraryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        itineraryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ItineraryItemResponse> addItem(
            @PathVariable String id,
            @Valid @RequestBody ItineraryItemRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itineraryService.addItem(id, request));
    }

    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<ItineraryItemResponse> updateItem(
            @PathVariable String id,
            @PathVariable String itemId,
            @Valid @RequestBody ItineraryItemRequest request
    ) {
        return ResponseEntity.ok(itineraryService.updateItem(id, itemId, request));
    }

    @PatchMapping("/{id}/items/{itemId}/move")
    public ResponseEntity<ItineraryItemResponse> moveItem(
            @PathVariable String id,
            @PathVariable String itemId,
            @Valid @RequestBody MoveItemRequest request
    ) {
        return ResponseEntity.ok(itineraryService.moveItem(id, itemId, request));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable String id,
            @PathVariable String itemId
    ) {
        itineraryService.deleteItem(id, itemId);
        return ResponseEntity.noContent().build();
    }
}
