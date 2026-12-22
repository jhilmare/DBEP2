package com.perutravel.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public class ItineraryDtos {

    public record ItineraryRequest(
            @NotBlank(message = "El título es obligatorio.")
            @Size(min = 2, max = 150)
            String title,
            @NotBlank(message = "La fecha de inicio es obligatoria (AAAA-MM-DD).")
            String startDateIso,
            @Min(value = 1, message = "Mínimo 1 día.")
            @Max(value = 30, message = "Máximo 30 días.")
            int daysCount,
            @Size(max = 1000)
            String notes
    ) {}

    public record ItineraryItemRequest(
            @Min(value = 1, message = "El día debe ser mayor o igual a 1.")
            int dayNumber,
            int sortOrder,
            @NotBlank(message = "La hora o etiqueta es obligatoria.")
            String timeLabel,
            @NotBlank(message = "El título de la actividad es obligatorio.")
            @Size(max = 200)
            String title,
            String placeId,
            @Size(max = 800)
            String notes
    ) {}

    public record MoveItemRequest(
            @Min(1) int dayNumber,
            int sortOrder
    ) {}

    public record ItineraryItemResponse(
            String id,
            String itineraryId,
            int dayNumber,
            int sortOrder,
            String timeLabel,
            String title,
            String placeId,
            String notes
    ) {}

    public record ItineraryResponse(
            String id,
            String userId,
            String title,
            String startDateIso,
            String endDateIso,
            int daysCount,
            String notes,
            List<ItineraryItemResponse> items
    ) {}
}
