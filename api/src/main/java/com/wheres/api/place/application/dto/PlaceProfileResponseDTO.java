package com.wheres.api.place.application.dto;

import com.wheres.api.category.application.dto.CategoryDTO;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.util.List;
import java.util.Map;

public record PlaceProfileResponseDTO(
        ProfileDTO profile,
        String aliasName,
        CategoryDTO category,
        boolean isOpen,
        PlaceFilterDTO filter,
        Map<Integer, List<OpeningHour>> openingHours
) {
}
