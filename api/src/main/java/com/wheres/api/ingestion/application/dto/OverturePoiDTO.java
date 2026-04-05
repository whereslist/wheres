package com.wheres.api.ingestion.application.dto;

import java.util.List;
import java.util.Map;

/**
 * Represents a single POI from the Overture Maps places theme (GeoJSON feature).
 * Overture schema: https://docs.overturemaps.org/schema/reference/places/place
 */
public record OverturePoiDTO(
        String id,
        String name,
        Double latitude,
        Double longitude,
        String primaryCategory,
        List<String> alternateCategories,
        String countryCode,
        String region,
        String locality,
        String postcode,
        String freeform,          // street address
        String websiteUrl,
        List<String> phones,
        List<String> emails,
        Map<String, Object> raw   // raw properties for hashing
) {}
