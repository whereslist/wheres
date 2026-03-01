package com.wheres.api.product.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.product.domain.model.DeliveryType;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.time.LocalDate;
import java.util.List;

public record ProductResponseDTO(
        String slug,
        String ownerAliasName,
        AliasType ownerAliasType,
        boolean showSeller,
        String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        ProductType type,
        PriceUnit priceUnit,
        ProductCategory category,
        ProductCondition condition,
        ProductStatus status,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        String contactPhone,
        String contactEmail,
        List<String> photoUrls,
        LocalDate createdAt,
        LocalDate updatedAt,
        long viewCount,
        boolean negotiable,
        DeliveryType deliveryType,
        Integer bedrooms,
        Integer areaM2,
        Integer vehicleYear,
        Integer mileageKm
) {}
