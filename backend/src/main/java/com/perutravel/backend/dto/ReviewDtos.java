package com.perutravel.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewDtos {

    public record ReviewRequest(
            @NotBlank(message = "El lugar es obligatorio.")
            String placeId,
            @Min(value = 1, message = "La puntuación mínima es 1.")
            @Max(value = 5, message = "La puntuación máxima es 5.")
            int rating,
            @NotBlank(message = "El comentario es obligatorio.")
            @Size(min = 3, max = 1200, message = "El comentario debe tener entre 3 y 1200 caracteres.")
            String comment
    ) {}

    public record ReviewUpdateRequest(
            @Min(value = 1, message = "La puntuación mínima es 1.")
            @Max(value = 5, message = "La puntuación máxima es 5.")
            int rating,
            @NotBlank(message = "El comentario es obligatorio.")
            @Size(min = 3, max = 1200, message = "El comentario debe tener entre 3 y 1200 caracteres.")
            String comment
    ) {}

    public record ReviewResponse(
            String id,
            String placeId,
            String userId,
            String userName,
            int rating,
            String comment,
            String createdAtIso
    ) {}
}
