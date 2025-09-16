package com.wheres.api.address.application.dto;

import com.wheres.api.city.application.dto.CityResponseDTO;
import com.wheres.api.country.application.dto.CountryResponseDTO;
import com.wheres.api.locality.application.dto.LocalityResponseDTO;
import com.wheres.api.neighborhood.application.dto.NeighborhoodResponseDTO;
import com.wheres.api.region.application.dto.RegionResponseDTO;
import com.wheres.api.street.application.dto.StreetResponseDTO;

public record AddressResponseDTO(
        Long id,
        String streetNumber,
        String unitNumber,
        StreetResponseDTO street,
        NeighborhoodResponseDTO neighborhood,
        LocalityResponseDTO locality,
        CityResponseDTO city,
        RegionResponseDTO region,
        CountryResponseDTO country
) {
}