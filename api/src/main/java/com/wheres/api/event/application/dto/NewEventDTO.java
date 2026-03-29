package com.wheres.api.event.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.event.domain.model.EventType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for creating a new event.
 */
public record NewEventDTO(
        @NotBlank(message = "O título do evento é obrigatório")
        String title,

        String description,

        @NotNull(message = "A data de início é obrigatória")
        LocalDateTime startDate,

        LocalDateTime endDate,

        @NotNull(message = "O tipo de evento é obrigatório")
        EventType eventType,

        Integer capacity,

        String externalUrl,

        String ownerAliasName,

        UUID placeId,

        String placeAliasName,

        @Valid
        NewAddressDTO address
) {
}
