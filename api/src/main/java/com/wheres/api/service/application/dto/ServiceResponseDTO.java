package com.wheres.api.service.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ServiceResponseDTO(
        String slug,
        String ownerAliasName,
        AliasType ownerAliasType,
        boolean showProvider,
        String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        ServicePriceUnit priceUnit,
        ServiceStatus status,
        String mode,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        String contactPhone,
        String contactEmail,
        List<String> photoUrls,
        LocalDate createdAt,
        Instant updatedAt,
        Integer experienceYears,
        Integer sessionDurationMinutes,
        boolean negotiable
) {}
