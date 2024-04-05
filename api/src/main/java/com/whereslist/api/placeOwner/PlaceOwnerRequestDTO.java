package com.whereslist.api.placeOwner;

import com.whereslist.api.place.PlaceRequestDTO;

import jakarta.validation.constraints.NotNull;

public record PlaceOwnerRequestDTO(@NotNull(message = "The place cannot be null") PlaceRequestDTO placeRequestDTO) {
}
