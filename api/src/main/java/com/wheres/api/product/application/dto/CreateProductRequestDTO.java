package com.wheres.api.product.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.product.domain.model.DeliveryType;
import com.wheres.api.product.domain.model.Furnished;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.UUID;

public record CreateProductRequestDTO(
        @NotBlank String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        ProductType type,
        PriceUnit priceUnit,
        ProductCategory category,
        ProductCondition condition,
        String ownerAliasName,
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address,
        ContactInfoDTO contactInfo,
        boolean showSeller,
        boolean listedOnProfile,
        List<String> photoUrls,
        Boolean negotiable,
        DeliveryType deliveryType,
        Integer bedrooms,
        Integer areaM2,
        Integer vehicleYear,
        Integer mileageKm,
        Integer bathrooms,
        Boolean petFriendly,
        Furnished furnished,
        Integer parkingSpots
) {}
