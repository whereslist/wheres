package com.whereslist.api.placeOwner;

import jakarta.validation.constraints.NotNull;

public record PlaceOwnerRequestDTO(
		@NotNull(message = "The place id cannot be null") Long placeId) {
}
