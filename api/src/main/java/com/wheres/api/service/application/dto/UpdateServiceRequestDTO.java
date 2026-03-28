package com.wheres.api.service.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.shared.feature.application.dto.AvailabilityRuleDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.shared.feature.application.dto.PriceDTO;

import java.util.List;
import java.util.UUID;

public record UpdateServiceRequestDTO(
        String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        ServicePriceUnit priceUnit,
        ServiceMode mode,
        ServiceStatus status,
        UUID categoryId,
        String ownerAliasName,
        UUID placeId,
        String placeAliasName,
        NewAddressDTO address,
        ContactInfoDTO contactInfo,
        Boolean showProvider,
        Boolean listedOnProfile,
        List<String> photoUrls,
        Integer sessionDurationMinutes,
        Boolean negotiable,
        String availabilityNote,
        List<AvailabilityRuleDTO> availabilityRules
) {}
