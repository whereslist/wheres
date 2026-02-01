package com.wheres.api.event.infrastructure.rest;

import com.wheres.api.event.application.dto.EventProfileResponseDTO;
import com.wheres.api.event.application.dto.NewEventDTO;
import com.wheres.api.event.application.usecase.CancelEventParticipationUseCase;
import com.wheres.api.event.application.usecase.ConfirmEventParticipationUseCase;
import com.wheres.api.event.application.usecase.CreateEventUseCase;
import com.wheres.api.event.application.usecase.FindEventByAliasNameUseCase;
import com.wheres.api.event.infrastructure.presenter.EventPresenter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Event operations.
 */
@RestController
@RequestMapping("/api")
public class EventController {

    private final CreateEventUseCase createEventUseCase;
    private final FindEventByAliasNameUseCase findEventByAliasNameUseCase;
    private final ConfirmEventParticipationUseCase confirmEventParticipationUseCase;
    private final CancelEventParticipationUseCase cancelEventParticipationUseCase;
    private final EventPresenter eventPresenter;

    public EventController(
            CreateEventUseCase createEventUseCase,
            FindEventByAliasNameUseCase findEventByAliasNameUseCase,
            ConfirmEventParticipationUseCase confirmEventParticipationUseCase,
            CancelEventParticipationUseCase cancelEventParticipationUseCase,
            EventPresenter eventPresenter) {
        this.createEventUseCase = createEventUseCase;
        this.findEventByAliasNameUseCase = findEventByAliasNameUseCase;
        this.confirmEventParticipationUseCase = confirmEventParticipationUseCase;
        this.cancelEventParticipationUseCase = cancelEventParticipationUseCase;
        this.eventPresenter = eventPresenter;
    }

    @GetMapping("/public/events/by-alias/{aliasName}")
    public ResponseEntity<EventProfileResponseDTO> findByAliasName(
            @PathVariable(required = false) @NotBlank String aliasName) {
        var result = findEventByAliasNameUseCase.execute(aliasName);
        var dto = eventPresenter.toEventProfileResponseDTO(result.event(), result.isFollowing(), result.isConfirmed());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/auth/events")
    public ResponseEntity<Void> create(@RequestBody(required = false) @Valid NewEventDTO dto) {
        createEventUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/auth/events/{aliasName}/confirm")
    public ResponseEntity<Void> confirmParticipation(
            @PathVariable(required = false) @NotBlank String aliasName) {
        confirmEventParticipationUseCase.execute(aliasName);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/auth/events/{aliasName}/confirm")
    public ResponseEntity<Void> cancelParticipation(
            @PathVariable(required = false) @NotBlank String aliasName) {
        cancelEventParticipationUseCase.execute(aliasName);
        return ResponseEntity.noContent().build();
    }
}
