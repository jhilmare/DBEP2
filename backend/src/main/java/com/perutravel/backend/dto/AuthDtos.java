package com.perutravel.backend.dto;

import com.perutravel.backend.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres.")
            String name,
            @NotBlank(message = "El correo es obligatorio.")
            @Email(message = "Correo electrónico inválido.")
            String email,
            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres.")
            String password
    ) {}

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio.")
            @Email(message = "Correo electrónico inválido.")
            String email,
            @NotBlank(message = "La contraseña es obligatoria.")
            String password
    ) {}

    public record UserResponse(
            String id,
            String name,
            String email,
            Role role,
            String photoUrl,
            String provider
    ) {}

    public record AuthResponse(
            String accessToken,
            String tokenType,
            UserResponse user
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres.")
            String name,
            @Size(max = 500, message = "URL de foto demasiado larga.")
            String photoUrl
    ) {}

    public record UpdateRoleRequest(
            Role role
    ) {}
}
