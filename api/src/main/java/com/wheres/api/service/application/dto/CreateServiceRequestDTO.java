package com.wheres.api.service.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.shared.feature.application.dto.AvailabilityRuleDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.UUID;

public record CreateServiceRequestDTO(
        @NotBlank String title,
        String description,
        String additionalInfo,
        PriceDTO price,
        ServicePriceUnit priceUnit,
        ServiceMode mode,
        UUID categoryId,
        String ownerAliasName,
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address,
        ContactInfoDTO contactInfo,
        boolean showProvider,
        boolean listedOnProfile,
        List<String> photoUrls,
        Integer sessionDurationMinutes,
        Boolean negotiable,
        String availabilityNote,
        List<AvailabilityRuleDTO> availabilityRules
) {}
