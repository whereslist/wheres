package com.wheres.api.place.application.dto;

import com.wheres.api.address.application.dto.AddressDTO;
import com.wheres.api.shared.feature.application.dto.PhoneNumberDTO;

import java.util.UUID;

public record NewPlaceDTO(
        String name,
        String description,
        UUID categoryId,
        AddressDTO address,
        PhoneNumberDTO phoneNumber,
        PlaceFilterDTO placeFilter
) {
}
