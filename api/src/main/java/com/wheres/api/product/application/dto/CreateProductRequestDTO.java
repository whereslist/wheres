package com.wheres.api.product.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateProductRequestDTO(
        @NotBlank String ownerAliasName,
        @NotBlank String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        @NotNull ProductCondition condition,
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address,
        String contactPhone,
        String contactEmail,
        boolean showSeller,
        boolean listedOnProfile,
        List<String> photoUrls
) {}
