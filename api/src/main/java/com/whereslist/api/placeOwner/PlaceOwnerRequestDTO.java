package com.whereslist.api.placeOwner;

import com.whereslist.api.place.boundary.PlaceCreateRequestDTO;
import jakarta.validation.constraints.NotNull;

public record PlaceOwnerRequestDTO(@NotNull(message = "The place cannot be null") PlaceCreateRequestDTO placeCreateRequestDTO) {
}
