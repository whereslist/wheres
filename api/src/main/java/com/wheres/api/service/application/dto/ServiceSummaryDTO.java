package com.wheres.api.service.application.dto;

import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.util.List;
import java.util.Map;

/**
 * Lightweight DTO for service listing/card views.
 * Contains only the fields needed to render a service card.
 */
public record ServiceSummaryDTO(
        String slug,
        String title,
        String photoUrl,
        PriceDTO price,
        ServicePriceUnit priceUnit,
        String mode,
        ServiceStatus status,
        String addressFormatted,
        Integer experienceYears,
        String availabilityNote,
        Map<String, List<String>> availableSlots,
        Double reviewScore,
        Integer reviewCount
) {}
