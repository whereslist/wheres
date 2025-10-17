package com.wheres.api.place.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.wheres.api.address.application.dto.AddressDTO;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NewPlaceDTO(
        String name,
        String description,
        UUID categoryId,
        AddressDTO address,
        @JsonUnwrapped PlaceFilterDTO placeFilter
) {
}
