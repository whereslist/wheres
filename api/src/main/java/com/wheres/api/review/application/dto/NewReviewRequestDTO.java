package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.math.BigDecimal;

public record NewReviewRequestDTO(
        Float rating,
        PriceRange priceRange, // Added priceRange
        String commentary,
        PriceDTO averageSpent
) {
}
