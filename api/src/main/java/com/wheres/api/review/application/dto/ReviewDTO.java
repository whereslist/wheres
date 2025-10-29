package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;

public record ReviewDTO(
        Integer rating,
        String commentary,
        PriceRange priceRange,
        String personName,
        String personAliasName,
        String personPhotoUrl
) {
}
