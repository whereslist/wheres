package com.wheres.api.agenda.application.dto;

import com.wheres.api.agenda.domain.model.AgendaItemType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateAgendaItemRequestDTO(
        @NotNull AgendaItemType type,
        String placeAliasName,
        String title,
        @NotNull LocalDate scheduledDate,
        LocalTime scheduledStartTime,
        LocalTime scheduledEndTime,
        String locationName,
        String notes
) {}
