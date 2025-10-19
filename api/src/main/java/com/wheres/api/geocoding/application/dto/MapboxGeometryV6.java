package com.wheres.api.geocoding.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MapboxGeometryV6(
        String type,
        List<Double> coordinates
) {}