package com.perutravel.backend.dto;

import com.perutravel.backend.entity.BusinessCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BusinessDtos {

    public record BusinessRequest(
            @NotBlank(message = "El nombre del negocio es obligatorio.")
            @Size(max = 150)
            String name,
            @NotBlank(message = "La descripción es obligatoria.")
            @Size(max = 1500)
            String description,
            @NotNull(message = "La categoría es obligatoria.")
            BusinessCategory category,
            @NotBlank(message = "La región es obligatoria.")
            @Size(max = 80)
            String region,
            @NotBlank(message = "La dirección es obligatoria.")
            @Size(max = 250)
            String address,
            @NotBlank(message = "El horario es obligatorio.")
            @Size(max = 160)
            String schedule,
            String contactPhone,
            String contactEmail,
            double latitude,
            double longitude,
            String photoUrl
    ) {}

    public record BusinessResponse(
            String id,
            String name,
            String description,
            BusinessCategory category,
            String region,
            String address,
            String schedule,
            String contactPhone,
            String contactEmail,
            double latitude,
            double longitude,
            String photoUrl,
            String ownerId,
            Double distanceKm
    ) {}
}
