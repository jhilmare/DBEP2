package com.perutravel.backend.service;

import com.perutravel.backend.dto.ReviewDtos.*;
import com.perutravel.backend.entity.ReviewEntity;
import com.perutravel.backend.entity.Role;
import com.perutravel.backend.entity.UserEntity;
import com.perutravel.backend.exception.CustomExceptions;
import com.perutravel.backend.repository.PlaceRepository;
import com.perutravel.backend.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PlaceRepository placeRepository;
    private final CurrentUserService currentUserService;

    public ReviewService(
            ReviewRepository reviewRepository,
            PlaceRepository placeRepository,
            CurrentUserService currentUserService
    ) {
        this.reviewRepository = reviewRepository;
        this.placeRepository = placeRepository;
        this.currentUserService = currentUserService;
    }

    public List<ReviewResponse> listByPlace(String placeId) {
        return reviewRepository.findByPlaceIdOrderByCreatedAtIsoDesc(placeId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse create(ReviewRequest req) {
        UserEntity user = currentUserService.requireCurrentUser();
        if (!placeRepository.existsById(req.placeId())) {
            throw new CustomExceptions.ResourceNotFoundException("El destino indicado no existe.");
        }
        if (reviewRepository.existsByPlaceIdAndUserId(req.placeId(), user.getId())) {
            throw new CustomExceptions.ConflictException("Ya registraste una reseña para este destino. Edita tu reseña existente.");
        }
        ReviewEntity r = new ReviewEntity();
        r.setId("rev-" + UUID.randomUUID().toString().substring(0, 8));
        r.setPlaceId(req.placeId());
        r.setUserId(user.getId());
        r.setUserName(user.getName());
        r.setRating(req.rating());
        r.setComment(req.comment().trim());
        r.setCreatedAtIso(LocalDate.now().toString());
        r.setUpdatedAt(Instant.now());
        return toResponse(reviewRepository.save(r));
    }

    @Transactional
    public ReviewResponse update(String id, ReviewUpdateRequest req) {
        UserEntity user = currentUserService.requireCurrentUser();
        ReviewEntity r = reviewRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Reseña no encontrada."));
        if (!user.getId().equals(r.getUserId())) {
            throw new CustomExceptions.ForbiddenException("Solo el autor puede editar su propia reseña.");
        }
        r.setRating(req.rating());
        r.setComment(req.comment().trim());
        r.setUserName(user.getName());
        r.setUpdatedAt(Instant.now());
        return toResponse(reviewRepository.save(r));
    }

    @Transactional
    public void delete(String id) {
        UserEntity user = currentUserService.requireCurrentUser();
        ReviewEntity r = reviewRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Reseña no encontrada."));
        if (user.getRole() != Role.ADMIN && !user.getId().equals(r.getUserId())) {
            throw new CustomExceptions.ForbiddenException("Solo el autor o un administrador puede eliminar esta reseña.");
        }
        reviewRepository.delete(r);
    }

    private ReviewResponse toResponse(ReviewEntity r) {
        return new ReviewResponse(
                r.getId(), r.getPlaceId(), r.getUserId(), r.getUserName(),
                r.getRating(), r.getComment(), r.getCreatedAtIso()
        );
    }
}
