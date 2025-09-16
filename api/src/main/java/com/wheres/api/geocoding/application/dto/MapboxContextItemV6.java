package com.wheres.api.geocoding.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MapboxContextItemV6(
        @JsonProperty("mapbox_id") String mapboxId,
        String name,
        @JsonProperty("country_code") String countryCode,
        @JsonProperty("country_code_alpha_3") String countryCodeAlpha3,
        @JsonProperty("region_code") String regionCode
) {
}