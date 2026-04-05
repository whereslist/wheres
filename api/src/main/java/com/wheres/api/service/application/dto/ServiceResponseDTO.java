package com.wheres.api.service.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.shared.feature.application.dto.PublicAvailabilityRuleDTO;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ServiceResponseDTO(
        String slug,
        String ownerAliasName,
        AliasType ownerAliasType,
        String ownerPhotoUrl,
        boolean showProvider,
        String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        ServicePriceUnit priceUnit,
        ServiceStatus status,
        String mode,
        UUID categoryId,
        String categoryName,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        ContactInfoDTO contactInfo,
        List<String> photoUrls,
        LocalDate createdAt,
        Instant updatedAt,
        Integer sessionDurationMinutes,
        boolean negotiable,
        String availabilityNote,
        List<PublicAvailabilityRuleDTO> availabilityRules,
        ReviewSummaryDTO reviewSummary
) {}
