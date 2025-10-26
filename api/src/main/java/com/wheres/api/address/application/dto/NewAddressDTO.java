package com.wheres.api.address.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NewAddressDTO(
        String countryCode,
        BigDecimal latitude,
        BigDecimal longitude,
        String regionCode,
        String postalCode,
        String districtName,
        String cityName,
        String localityName,
        String neighborhoodName,
        String streetName,
        String formattedAddress,
        String number,
        String unitNumber
) {
}
