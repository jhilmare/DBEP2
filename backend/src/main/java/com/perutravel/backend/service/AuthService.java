package com.perutravel.backend.service;

import com.perutravel.backend.dto.AuthDtos.*;
import com.perutravel.backend.entity.Role;
import com.perutravel.backend.entity.UserEntity;
import com.perutravel.backend.exception.CustomExceptions;
import com.perutravel.backend.repository.UserRepository;
import com.perutravel.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CurrentUserService currentUserService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new CustomExceptions.ConflictException("Ya existe una cuenta registrada con ese correo.");
        }

        // El rol se asigna estrictamente en el servidor (nunca desde el cliente Android)
        UserEntity user = new UserEntity();
        user.setId("usr-" + UUID.randomUUID().toString().substring(0, 8));
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setProvider("EMAIL");
        user.setCreatedAt(Instant.now());

        UserEntity saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getEmail(), saved.getRole());
        return new AuthResponse(token, "Bearer", toResponse(saved));
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        UserEntity user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new CustomExceptions.UnauthorizedException("Correo o contraseña incorrectos."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new CustomExceptions.UnauthorizedException("Correo o contraseña incorrectos.");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, "Bearer", toResponse(user));
    }

    public void logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtService.revokeToken(authHeader.substring(7).trim());
        }
    }

    public UserResponse getMe() {
        return toResponse(currentUserService.requireCurrentUser());
    }

    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        UserEntity user = currentUserService.requireCurrentUser();
        user.setName(request.name().trim());
        if (request.photoUrl() != null) {
            user.setPhotoUrl(request.photoUrl().isBlank() ? null : request.photoUrl().trim());
        }
        return toResponse(userRepository.save(user));
    }

    public List<UserResponse> listAllUsers() {
        return userRepository.findAll().stream().map(AuthService::toResponse).toList();
    }

    @Transactional
    public UserResponse updateUserRole(String userId, UpdateRoleRequest request) {
        if (request == null || request.role() == null) {
            throw new CustomExceptions.BadRequestException("Debes indicar un rol válido.");
        }
        UserEntity target = userRepository.findById(userId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Usuario no encontrado."));
        target.setRole(request.role());
        return toResponse(userRepository.save(target));
    }

    public static UserResponse toResponse(UserEntity u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getPhotoUrl(), u.getProvider());
    }
}
