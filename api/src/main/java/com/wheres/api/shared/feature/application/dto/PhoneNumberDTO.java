package com.wheres.api.shared.feature.application.dto;

import jakarta.validation.constraints.NotBlank;

public record PhoneNumberDTO(
        @NotBlank String countryCode,
        @NotBlank String number
) {
}