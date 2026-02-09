package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.math.BigDecimal;
// Removed java.util.List import as 'reviews' list is removed

public record ReviewSummaryDTO(
        Integer reviewsQuantity, // Added reviewsQuantity
        Double score, // Changed score to Double for average
        PriceDTO averageSpent,
        PriceRange priceRange,
        String priceRangeLabel
) {
}
