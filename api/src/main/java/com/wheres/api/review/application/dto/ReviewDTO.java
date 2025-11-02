package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;

import java.time.LocalDate;
import java.util.UUID;

public record ReviewDTO(
        UUID id,
        Integer rating,
        String commentary,
        PriceRange priceRange,
        LocalDate createdAt,
        LocalDate updatedAt,
        ReviewerDTO reviewer
) {
}
