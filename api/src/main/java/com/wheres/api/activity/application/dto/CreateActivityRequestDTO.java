package com.wheres.api.activity.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateActivityRequestDTO(
        @NotBlank String title,
        String description,
        String ownerAliasName,
        String placeAliasName,
        @Valid NewAddressDTO address,
        UUID categoryId,
        List<ActivityScheduleDTO> schedules,
        boolean free,
        BigDecimal price,
        String currency,
        Integer capacity,
        List<String> tags
) {}
