package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;

import java.util.List;

public record ReviewSummaryDTO(
        List<ReviewDTO> reviews,
        Integer score,
        PriceRange priceRange,
        String priceRangeLabel
) {
}
