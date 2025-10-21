package com.wheres.api.country.application.dto;

public record CountryResponseDTO(
        String countryCode,
        String countryCodeAlpha2,
        String name
) {
}