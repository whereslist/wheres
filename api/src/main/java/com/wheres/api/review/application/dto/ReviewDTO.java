package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ReviewDTO(
        UUID id,
        Float rating,
        Boolean recommends,
        PriceRange priceRange,
        String commentary,
        PriceDTO averageSpent,
        Instant createdAt,
        LocalDate updatedAt,
        ReviewerDTO reviewer
) {
}
