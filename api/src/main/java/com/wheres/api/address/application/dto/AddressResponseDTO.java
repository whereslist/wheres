package com.wheres.api.address.application.dto;

import java.math.BigDecimal;

public record AddressResponseDTO(
        Long id,
        String formattedAddress,
        BigDecimal latitude,
        BigDecimal longitude,
        String number,
        String unitNumber,
        CountryDTO country,
        RegionDTO region
) {
    public record CountryDTO(
            String countryCode,
            String countryCodeAlpha2,
            String name
    ) {}

    public record RegionDTO(
            String regionShortCode,
            String name
    ) {}
}
