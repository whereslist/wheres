package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;

public record NewReviewRequestDTO(
        Integer rating,
        String commentary,
        PriceRange priceRange
) {
}
