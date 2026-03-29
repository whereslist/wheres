package com.wheres.api.event.infrastructure.rest;

import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.event.application.dto.EventParticipantDTO;
import com.wheres.api.event.application.dto.EventProfileResponseDTO;
import com.wheres.api.event.application.dto.NewEventDTO;
import com.wheres.api.event.application.dto.ScheduleItemResponseDTO;
import com.wheres.api.event.application.dto.UpdateEventAddressDTO;
import com.wheres.api.event.application.dto.UpdateEventDetailsRequestDTO;
import com.wheres.api.event.application.usecase.CancelEventParticipationUseCase;
import com.wheres.api.event.application.usecase.ConfirmEventParticipationUseCase;
import com.wheres.api.event.application.usecase.CreateEventUseCase;
import com.wheres.api.event.application.usecase.FindEventByAliasNameUseCase;
import com.wheres.api.event.application.usecase.FindEventsByOwnerUseCase;
import com.wheres.api.event.application.usecase.GetEventParticipantsUseCase;
import com.wheres.api.event.application.usecase.UpdateEventAddressUseCase;
import com.wheres.api.event.application.usecase.UpdateEventDetailsUseCase;
import com.wheres.api.event.application.usecase.UploadEventPhotoUseCase;
import com.wheres.api.event.application.dto.EventListingFilter;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.event.infrastructure.presenter.EventPresenter;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.shared.validation.annotation.ValidImageFile;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.wheres.api.event.application.dto.EventSummaryDTO;

/**
 * REST Controller for Event operations.
 */
@RestController
@RequestMapping("/api")
public class EventController {

    private final CreateEventUseCase createEventUseCase;
    private final FindEventByAliasNameUseCase findEventByAliasNameUseCase;
    private final FindEventsByOwnerUseCase findEventsByOwnerUseCase;
    private final UpdateEventDetailsUseCase updateEventDetailsUseCase;
    private final UpdateEventAddressUseCase updateEventAddressUseCase;
    private final UploadEventPhotoUseCase uploadEventPhotoUseCase;
    private final ConfirmEventParticipationUseCase confirmEventParticipationUseCase;
    private final CancelEventParticipationUseCase cancelEventParticipationUseCase;
    private final GetEventParticipantsUseCase getEventParticipantsUseCase;
    private final EventRepository eventRepository;
    private final EventPresenter eventPresenter;
    private final CommunityAccessService communityAccessService;

    public EventController(
            CreateEventUseCase createEventUseCase,
            FindEventByAliasNameUseCase findEventByAliasNameUseCase,
            FindEventsByOwnerUseCase findEventsByOwnerUseCase,
            UpdateEventDetailsUseCase updateEventDetailsUseCase,
            UpdateEventAddressUseCase updateEventAddressUseCase,
            UploadEventPhotoUseCase uploadEventPhotoUseCase,
            ConfirmEventParticipationUseCase confirmEventParticipationUseCase,
            CancelEventParticipationUseCase cancelEventParticipationUseCase,
            GetEventParticipantsUseCase getEventParticipantsUseCase,
            EventRepository eventRepository,
            EventPresenter eventPresenter,
            CommunityAccessService communityAccessService) {
        this.createEventUseCase = createEventUseCase;
        this.findEventByAliasNameUseCase = findEventByAliasNameUseCase;
        this.findEventsByOwnerUseCase = findEventsByOwnerUseCase;
        this.updateEventDetailsUseCase = updateEventDetailsUseCase;
        this.updateEventAddressUseCase = updateEventAddressUseCase;
        this.uploadEventPhotoUseCase = uploadEventPhotoUseCase;
        this.confirmEventParticipationUseCase = confirmEventParticipationUseCase;
        this.cancelEventParticipationUseCase = cancelEventParticipationUseCase;
        this.getEventParticipantsUseCase = getEventParticipantsUseCase;
        this.eventRepository = eventRepository;
        this.eventPresenter = eventPresenter;
        this.communityAccessService = communityAccessService;
    }

    @GetMapping("/public/events/by-alias/{aliasName}")
    public ResponseEntity<EventProfileResponseDTO> findByAliasName(
            @PathVariable() @NotBlank String aliasName) {
        var result = findEventByAliasNameUseCase.execute(aliasName);
        var dto = eventPresenter.toEventProfileResponseDTO(result.event(), result.isFollowing(), result.isConfirmed(), result.isFavorite());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/public/events/{aliasName}/schedule")
    public ResponseEntity<List<ScheduleItemResponseDTO>> getEventSchedule(
            @PathVariable() @NotBlank String aliasName) {
        var event = eventRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
        var dtos = eventPresenter.buildScheduleItemDtos(event);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/private/events")
    public ResponseEntity<List<EventProfileResponseDTO>> listEventsByOwner(
            @AuthenticationPrincipal(expression = "account.id") UUID ownerId) {
        var eventsDomain = findEventsByOwnerUseCase.execute(ownerId);
        var dto = eventsDomain.stream()
            .map(event -> eventPresenter.toEventProfileResponseDTO(event, false, false, false))
                .toList();
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/public/events")
    public ResponseEntity<Page<EventSummaryDTO>> listPublicEventsByOwner(
            @RequestParam(name = "ownerAlias", required = true) String ownerAlias,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "dateFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "dateTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(name = "priceMin", required = false) BigDecimal priceMin,
            @RequestParam(name = "priceMax", required = false) BigDecimal priceMax,
            @RequestParam(name = "sort", defaultValue = "newest") String sort) {

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        communityAccessService.assertCanViewContent(ownerAlias);

        var filter = new EventListingFilter();
        filter.setQ(q);
        filter.setStatus(status);
        filter.setDateFrom(dateFrom);
        filter.setDateTo(dateTo);
        filter.setPriceMin(priceMin);
        filter.setPriceMax(priceMax);
        filter.setSort(sort);

        var events = eventRepository.findListedByOwnerAliasName(ownerAlias, pageable, filter);
        Page<EventSummaryDTO> dtoPage = events.map(eventPresenter::toEventSummaryDTO);
        return ResponseEntity.ok(dtoPage);
    }

    @PostMapping("/auth/events")
    public ResponseEntity<Void> create(@RequestBody() @Valid NewEventDTO dto) {
        createEventUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/auth/events/{aliasName}/confirm")
    public ResponseEntity<Void> confirmParticipation(
            @PathVariable() @NotBlank String aliasName) {
        confirmEventParticipationUseCase.execute(aliasName);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/auth/events/{aliasName}/confirm")
    public ResponseEntity<Void> cancelParticipation(
            @PathVariable() @NotBlank String aliasName) {
        cancelEventParticipationUseCase.execute(aliasName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public/events/{aliasName}/participants")
    public ResponseEntity<List<EventParticipantDTO>> getEventParticipants(
            @PathVariable() @NotBlank String aliasName) {
        var dtos = getEventParticipantsUseCase.execute(aliasName);
        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/protected/events/{aliasName}/patch-details")
    public ResponseEntity<Void> patchEventDetails(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestBody(required = false) @Valid UpdateEventDetailsRequestDTO dto) {
        updateEventDetailsUseCase.execute(aliasName, dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/events/{aliasName}/upload-photo")
    public ResponseEntity<EventProfileResponseDTO> uploadPhoto(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestParam("file") @ValidImageFile MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType()
        );
        var result = uploadEventPhotoUseCase.execute(aliasName, fileInput);
        var dto = eventPresenter.toEventProfileResponseDTO(result.event(), result.isFollowing(), result.isConfirmed(), result.isFavorite());
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/protected/events/{aliasName}/address")
    public ResponseEntity<EventProfileResponseDTO> updateAddress(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestBody(required = false) @Valid UpdateEventAddressDTO addressDTO,
            @AuthenticationPrincipal(expression = "account.id") UUID accountId) {
        var result = updateEventAddressUseCase.execute(aliasName, addressDTO, accountId);
        var dto = eventPresenter.toEventProfileResponseDTO(result, false, false, false);
        return ResponseEntity.ok(dto);
    }
}
