package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.util.List;

public record UpdateProductRequestDTO(
        String title,
        String description,
        PriceDTO price,
        ProductCondition condition,
        String locationLabel,
        String contactPhone,
        String contactEmail,
        Boolean showSeller,
        Boolean listedOnProfile,
        List<String> photoUrls
) {}
