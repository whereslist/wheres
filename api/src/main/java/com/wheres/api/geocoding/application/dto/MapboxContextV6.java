package com.wheres.api.geocoding.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MapboxContextV6(
        MapboxContextItemV6 country,
        MapboxContextItemV6 region,
        MapboxContextItemV6 district,
        MapboxContextItemV6 place,
        MapboxContextItemV6 postcode,
        MapboxContextItemV6 locality,
        MapboxContextItemV6 neighborhood
) {
}