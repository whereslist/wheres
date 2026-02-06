package com.wheres.api.geocoding.application.gateway;

import com.wheres.api.geocoding.application.dto.MapboxResponseV6;
import reactor.core.publisher.Mono;

public interface GeocodingGateway {
    Mono<MapboxResponseV6> search(String query, String countryCode, String regionCode, String types, String language);

    Mono<MapboxResponseV6> reverse(Double longitude, Double latitude, String country, String types, String language);
}