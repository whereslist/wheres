package com.whereslist.api.dto;

import jakarta.validation.constraints.NotNull;

public record AccountPlaceOwnerRequestDTO(
		@NotNull(message = "The place id cannot be null") Long placeId) {
}
