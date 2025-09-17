package com.wheres.api.geocoding.application.gateway;

import com.wheres.api.geocoding.application.dto.MapboxResponseV6;
import reactor.core.publisher.Mono;

public interface GeocodingGateway {
    Mono<MapboxResponseV6> search(String query, String country, String language, String types);
}
