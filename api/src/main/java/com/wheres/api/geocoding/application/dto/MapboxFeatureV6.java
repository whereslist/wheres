package com.wheres.api.geocoding.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MapboxFeatureV6(
        String id,
        MapboxPropertiesV6 properties,
        MapboxGeometryV6 geometry
) {
}