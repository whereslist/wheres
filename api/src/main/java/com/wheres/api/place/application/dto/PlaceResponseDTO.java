package com.wheres.api.place.application.dto;

import com.wheres.api.category.application.dto.CategoryResponseDTO;
import com.wheres.api.openingHour.domain.entity.OpeningHour;

import java.util.List;
import java.util.Map;

public record PlaceResponseDTO(
        String name,
        String photoUrl,
        String aliasName,
        String description,
        CategoryResponseDTO category,
        boolean isOpen,
        boolean isCommercial,
        boolean isMobile,
        boolean isNature,
        boolean isResidence,
        boolean isPublicSpace,
        Map<Integer, List<OpeningHour>> openingHoursByDay
) {
}
