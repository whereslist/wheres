package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductCondition;

import java.math.BigDecimal;
import java.util.List;

public record UpdateProductRequestDTO(
        String title,
        String description,
        BigDecimal price,
        String currency,
        ProductCondition condition,
        String locationLabel,
        String contactPhone,
        String contactEmail,
        Boolean showSeller,
        Boolean listedOnProfile,
        List<String> photoUrls
) {}
