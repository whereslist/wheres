package com.wheres.api.postalCode.application.dto;

import java.util.UUID;

public record PostalCodeDTO(
        String code,
        UUID countryId
) {
}
