package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductRequestDTO(
        @NotBlank String ownerAliasName,
        @NotBlank String title,
        String description,
        BigDecimal price,
        String currency,
        @NotNull ProductCondition condition,
        String locationLabel,
        String contactPhone,
        String contactEmail,
        boolean showSeller,
        boolean listedOnProfile,
        List<String> photoUrls
) {}
