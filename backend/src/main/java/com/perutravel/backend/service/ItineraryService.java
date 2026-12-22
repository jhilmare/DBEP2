package com.perutravel.backend.service;

import com.perutravel.backend.dto.ItineraryDtos.*;
import com.perutravel.backend.entity.ItineraryEntity;
import com.perutravel.backend.entity.ItineraryItemEntity;
import com.perutravel.backend.entity.Role;
import com.perutravel.backend.entity.UserEntity;
import com.perutravel.backend.exception.CustomExceptions;
import com.perutravel.backend.repository.ItineraryItemRepository;
import com.perutravel.backend.repository.ItineraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ItineraryService {

    private final ItineraryRepository itineraryRepository;
    private final ItineraryItemRepository itemRepository;
    private final CurrentUserService currentUserService;

    public ItineraryService(
            ItineraryRepository itineraryRepository,
            ItineraryItemRepository itemRepository,
            CurrentUserService currentUserService
    ) {
        this.itineraryRepository = itineraryRepository;
        this.itemRepository = itemRepository;
        this.currentUserService = currentUserService;
    }

    public List<ItineraryResponse> listMine() {
        UserEntity user = currentUserService.requireCurrentUser();
        List<ItineraryEntity> list = (user.getRole() == Role.ADMIN)
                ? itineraryRepository.findAll()
                : itineraryRepository.findByUserIdOrderByStartDateIsoAsc(user.getId());
        return list.stream().map(this::toResponse).toList();
    }

    public ItineraryResponse getById(String id) {
        ItineraryEntity entity = findAndAuthorize(id);
        return toResponse(entity);
    }

    @Transactional
    public ItineraryResponse create(ItineraryRequest req) {
        UserEntity user = currentUserService.requireCurrentUser();
        String endDate = computeEndDateIso(req.startDateIso(), req.daysCount());

        ItineraryEntity entity = new ItineraryEntity();
        entity.setId("it-" + UUID.randomUUID().toString().substring(0, 8));
        entity.setUserId(user.getId());
        entity.setTitle(req.title().trim());
        entity.setStartDateIso(req.startDateIso().trim());
        entity.setEndDateIso(endDate);
        entity.setDaysCount(req.daysCount());
        entity.setNotes(req.notes() == null ? "" : req.notes().trim());
        return toResponse(itineraryRepository.save(entity));
    }

    @Transactional
    public ItineraryResponse update(String id, ItineraryRequest req) {
        ItineraryEntity entity = findAndAuthorize(id);
        entity.setTitle(req.title().trim());
        entity.setStartDateIso(req.startDateIso().trim());
        entity.setDaysCount(req.daysCount());
        entity.setEndDateIso(computeEndDateIso(req.startDateIso(), req.daysCount()));
        entity.setNotes(req.notes() == null ? "" : req.notes().trim());
        return toResponse(itineraryRepository.save(entity));
    }

    @Transactional
    public void delete(String id) {
        ItineraryEntity entity = findAndAuthorize(id);
        itineraryRepository.delete(entity);
    }

    @Transactional
    public ItineraryItemResponse addItem(String itineraryId, ItineraryItemRequest req) {
        ItineraryEntity itinerary = findAndAuthorize(itineraryId);
        if (req.dayNumber() > itinerary.getDaysCount()) {
            throw new CustomExceptions.BadRequestException("El día supera la duración del itinerario (" + itinerary.getDaysCount() + " días).");
        }
        ItineraryItemEntity item = new ItineraryItemEntity();
        item.setId("iti-" + UUID.randomUUID().toString().substring(0, 8));
        item.setItinerary(itinerary);
        item.setDayNumber(req.dayNumber());
        item.setSortOrder(req.sortOrder());
        item.setTimeLabel(req.timeLabel().trim());
        item.setTitle(req.title().trim());
        item.setPlaceId(req.placeId());
        item.setNotes(req.notes() == null ? "" : req.notes().trim());
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItineraryItemResponse updateItem(String itineraryId, String itemId, ItineraryItemRequest req) {
        ItineraryEntity itinerary = findAndAuthorize(itineraryId);
        ItineraryItemEntity item = findItemInItinerary(itinerary, itemId);
        if (req.dayNumber() > itinerary.getDaysCount()) {
            throw new CustomExceptions.BadRequestException("El día supera la duración del itinerario.");
        }
        item.setDayNumber(req.dayNumber());
        item.setSortOrder(req.sortOrder());
        item.setTimeLabel(req.timeLabel().trim());
        item.setTitle(req.title().trim());
        item.setPlaceId(req.placeId());
        item.setNotes(req.notes() == null ? "" : req.notes().trim());
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItineraryItemResponse moveItem(String itineraryId, String itemId, MoveItemRequest req) {
        ItineraryEntity itinerary = findAndAuthorize(itineraryId);
        ItineraryItemEntity item = findItemInItinerary(itinerary, itemId);
        if (req.dayNumber() > itinerary.getDaysCount()) {
            throw new CustomExceptions.BadRequestException("El día destino supera la duración del itinerario.");
        }
        item.setDayNumber(req.dayNumber());
        item.setSortOrder(req.sortOrder());
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(String itineraryId, String itemId) {
        ItineraryEntity itinerary = findAndAuthorize(itineraryId);
        ItineraryItemEntity item = findItemInItinerary(itinerary, itemId);
        itinerary.getItems().remove(item);
        itemRepository.delete(item);
    }

    private ItineraryEntity findAndAuthorize(String id) {
        UserEntity user = currentUserService.requireCurrentUser();
        ItineraryEntity entity = itineraryRepository.findById(id)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Itinerario no encontrado."));
        if (user.getRole() != Role.ADMIN && !user.getId().equals(entity.getUserId())) {
            throw new CustomExceptions.ForbiddenException("No tienes permiso para acceder a este itinerario.");
        }
        return entity;
    }

    private ItineraryItemEntity findItemInItinerary(ItineraryEntity itinerary, String itemId) {
        return itinerary.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Parada no encontrada en el itinerario."));
    }

    private String computeEndDateIso(String startDateIso, int daysCount) {
        try {
            return LocalDate.parse(startDateIso.trim()).plusDays(Math.max(0, daysCount - 1)).toString();
        } catch (Exception ex) {
            throw new CustomExceptions.BadRequestException("Formato de fecha inválido. Usa AAAA-MM-DD.");
        }
    }

    private ItineraryResponse toResponse(ItineraryEntity e) {
        return new ItineraryResponse(
                e.getId(), e.getUserId(), e.getTitle(), e.getStartDateIso(),
                e.getEndDateIso(), e.getDaysCount(), e.getNotes(),
                e.getItems().stream().map(this::toItemResponse).toList()
        );
    }

    private ItineraryItemResponse toItemResponse(ItineraryItemEntity i) {
        return new ItineraryItemResponse(
                i.getId(), i.getItinerary().getId(), i.getDayNumber(),
                i.getSortOrder(), i.getTimeLabel(), i.getTitle(), i.getPlaceId(), i.getNotes()
        );
    }
}
