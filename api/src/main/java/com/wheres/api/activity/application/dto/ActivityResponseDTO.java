package com.wheres.api.activity.application.dto;

import com.wheres.api.activity.domain.model.ActivityStatus;
import com.wheres.api.activity.domain.model.SkillLevel;
import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.alias.domain.model.AliasType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ActivityResponseDTO(
        String slug,
        String ownerAliasName,
        AliasType ownerAliasType,
        String ownerPhotoUrl,
        String title,
        String description,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        String categoryName,
        List<ActivityScheduleDTO> schedules,
        boolean free,
        BigDecimal price,
        String currency,
        SkillLevel skillLevel,
        Integer capacity,
        ActivityStatus status,
        List<String> photoUrls,
        List<String> tags,
        int participantCount,
        Instant nextOccurrence,
        boolean happeningNow,
        Instant createdAt,
        Instant updatedAt
) {}
