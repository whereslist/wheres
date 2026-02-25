package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.time.LocalDate;
import java.util.List;

public record ProductResponseDTO(
        String slug,
        String ownerAliasName,
        boolean showSeller,
        String title,
        String description,
        PriceDTO price,
        ProductCondition condition,
        ProductStatus status,
        String locationLabel,
        String contactPhone,
        String contactEmail,
        List<String> photoUrls,
        LocalDate createdAt
) {}
