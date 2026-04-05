package com.wheres.api.service.application.dto;

import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.shared.feature.application.dto.PublicAvailabilityRuleDTO;

import java.util.List;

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
        String availabilityNote,
        List<PublicAvailabilityRuleDTO> availabilityRules,
        Double reviewScore,
        Integer reviewCount
) {}
