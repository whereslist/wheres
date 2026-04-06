package com.wheres.api.activity.application.dto;

import com.wheres.api.activity.domain.model.ActivityStatus;
import com.wheres.api.activity.domain.model.SkillLevel;
import com.wheres.api.address.application.dto.NewAddressDTO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateActivityRequestDTO(
        String title,
        String description,
        String ownerAliasName,
        String placeAliasName,
        @Valid NewAddressDTO address,
        UUID categoryId,
        List<ActivityScheduleDTO> schedules,
        Boolean free,
        BigDecimal price,
        String currency,
        SkillLevel skillLevel,
        Integer capacity,
        ActivityStatus status,
        List<String> tags
) {}
