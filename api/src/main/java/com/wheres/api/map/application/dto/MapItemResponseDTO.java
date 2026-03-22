package com.wheres.api.map.application.dto;

import com.wheres.api.map.domain.model.MapItemType;

import java.math.BigDecimal;

public record MapItemResponseDTO(
        String slug,
        MapItemType type,
        String title,
        String subtitle,
        String thumbnailUrl,
        BigDecimal latitude,
        BigDecimal longitude,
        String evidenceTag,
        String evidenceDetail,
        String alertType
) {}
