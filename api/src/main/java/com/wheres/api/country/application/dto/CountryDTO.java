package com.wheres.api.country.application.dto;

import java.util.UUID;

public record CountryDTO(
        String countryCode,
        String countryCodeAlpha2,
        String name
) {
}
