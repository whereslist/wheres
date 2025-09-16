package com.wheres.api.geocoding.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MapboxPropertiesV6(
        @JsonProperty("mapbox_id") String mapboxId,
        @JsonProperty("feature_type") String featureType,
        @JsonProperty("full_address") String fullAddress,
        String name,
        MapboxContextV6 context
) {}
