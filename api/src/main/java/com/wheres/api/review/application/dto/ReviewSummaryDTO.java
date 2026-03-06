package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.util.Map;

public record ReviewSummaryDTO(
        Integer reviewsQuantity,
        Double score,
        Double recommendationPercentage,
        PriceDTO averageSpent,
        PriceRange priceRange,
        String priceRangeLabel,
        Map<Integer, Long> ratingBreakdown,
        Map<String, Long> priceRangeBreakdown
) {
}
