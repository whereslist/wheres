package com.wheres.api.place.application.dto;

import com.wheres.api.address.application.dto.AddressDTO;
import com.wheres.api.openingHour.application.dto.OpeningHourDTO;
import com.wheres.api.shared.feature.application.dto.PhoneNumberDTO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.List;

public record PlaceRequestDTO(
        boolean agrees,
        String name,
        String description,
        String aliasName,
        Long categoryId,
        AddressDTO address,
        PhoneNumberDTO phoneNumber,
        PlaceFilterDTO placeFilter,
        List<OpeningHourDTO> openingHours,
        List<@Min(1) @Max(7) Integer> closedDays
) {
}
