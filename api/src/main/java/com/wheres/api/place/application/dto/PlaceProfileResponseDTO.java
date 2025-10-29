package com.wheres.api.place.application.dto;

import com.wheres.api.category.application.dto.CategoryDTO;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.util.List;
import java.util.Map;

public record PlaceProfileResponseDTO(
        ProfileDTO profile,
        String aliasName,
        String category,
        String addressFormatted,
        boolean isOpen,
        PlaceFilterDTO filter,
        Map<Integer, List<OpeningHour>> openingHours,
        ReviewSummaryDTO reviewSummary
) {
}
