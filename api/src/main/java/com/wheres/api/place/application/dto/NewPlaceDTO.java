package com.wheres.api.place.application.dto;

import com.wheres.api.address.application.dto.AddressDTO;
import com.wheres.api.shared.feature.application.dto.PhoneNumberDTO;

public record NewPlaceDTO(
        String name,
        String description,
        Long categoryId,
        AddressDTO address,
        PhoneNumberDTO phoneNumber,
        PlaceFilterDTO placeFilter
) {
}
