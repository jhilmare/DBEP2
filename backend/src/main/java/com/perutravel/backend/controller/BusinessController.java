package com.perutravel.backend.controller;

import com.perutravel.backend.dto.BusinessDtos.*;
import com.perutravel.backend.entity.BusinessCategory;
import com.perutravel.backend.service.BusinessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @GetMapping
    public ResponseEntity<List<BusinessResponse>> list(
            @RequestParam(required = false) BusinessCategory category,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ) {
        return ResponseEntity.ok(businessService.search(category, region, query, lat, lng));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<BusinessResponse>> nearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm
    ) {
        return ResponseEntity.ok(businessService.findNearby(lat, lng, radiusKm));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusinessResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(businessService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<BusinessResponse> create(@Valid @RequestBody BusinessRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<BusinessResponse> update(
            @PathVariable String id,
            @Valid @RequestBody BusinessRequest request
    ) {
        return ResponseEntity.ok(businessService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        businessService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
