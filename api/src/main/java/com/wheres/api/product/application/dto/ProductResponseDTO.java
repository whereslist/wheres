package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProductResponseDTO(
        String slug,
        String ownerAliasName,
        boolean showSeller,
        String title,
        String description,
        BigDecimal price,
        String currency,
        ProductCondition condition,
        ProductStatus status,
        String locationLabel,
        String contactPhone,
        String contactEmail,
        List<String> photoUrls,
        LocalDate createdAt
) {}
