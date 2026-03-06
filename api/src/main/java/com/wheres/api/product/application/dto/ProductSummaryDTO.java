package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.DeliveryType;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

/**
 * Lightweight DTO for product listing/card views.
 * Contains only the fields needed to render a product card.
 */
public record ProductSummaryDTO(
        String slug,
        String title,
        String photoUrl,
        PriceDTO price,
        PriceUnit priceUnit,
        ProductType type,
        ProductCondition condition,
        ProductStatus status,
        ProductCategory category,
        String addressFormatted,
        DeliveryType deliveryType,
        boolean negotiable,
        // Real-estate specific
        Integer bedrooms,
        Integer bathrooms,
        Integer areaM2,
        Integer parkingSpots,
        // Vehicle specific
        Integer vehicleYear,
        Integer mileageKm
) {}
