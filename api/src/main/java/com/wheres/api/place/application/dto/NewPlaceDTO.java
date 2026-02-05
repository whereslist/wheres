package com.wheres.api.place.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.category.application.dto.CategoryDTO;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NewPlaceDTO(
        String name,
        String description,
        CategoryDTO category,
        NewAddressDTO address,
        @JsonUnwrapped PlaceFilterDTO placeFilter,
        String parentPlaceAliasName
) {
}
