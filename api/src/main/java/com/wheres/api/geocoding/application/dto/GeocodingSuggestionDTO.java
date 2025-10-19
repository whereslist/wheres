package com.wheres.api.geocoding.application.dto;

public record GeocodingSuggestionDTO(
        String fullAddress,
        String featureType,
        String name,
        MapboxContextV6 context,
        Double longitude,
        Double latitude
) {}