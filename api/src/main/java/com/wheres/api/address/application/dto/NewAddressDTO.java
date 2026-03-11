package com.wheres.api.address.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NewAddressDTO(
        @NotBlank(message = "countryCode is required")
        String countryCode,
        @NotNull(message = "latitude is required")
        BigDecimal latitude,
        @NotNull(message = "longitude is required")
        BigDecimal longitude,
        String regionCode,
        String postalCode,
        String districtName,
        String cityName,
        String localityName,
        String neighborhoodName,
        String streetName,
        String displayAddress,
        @NotBlank(message = "formattedAddress is required")
        String formattedAddress,
        String number,
        String unitNumber
) {
}
