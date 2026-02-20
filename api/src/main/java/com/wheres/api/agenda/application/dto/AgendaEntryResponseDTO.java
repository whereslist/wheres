package com.wheres.api.agenda.application.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AgendaEntryResponseDTO(
        UUID id,
        String type,
        String title,
        String aliasName,
        String photoUrl,
        LocalDate scheduledDate,
        LocalTime scheduledStartTime,
        String locationLabel,
        String notes
) {}
