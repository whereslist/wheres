package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateProductRequestDTO(
        @NotBlank String ownerAliasName,
        @NotBlank String title,
        String description,
        PriceDTO price,
        @NotNull ProductCondition condition,
        String locationLabel,
        String contactPhone,
        String contactEmail,
        boolean showSeller,
        boolean listedOnProfile,
        List<String> photoUrls
) {}
