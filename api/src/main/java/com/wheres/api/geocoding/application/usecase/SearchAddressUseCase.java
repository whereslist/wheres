package com.wheres.api.geocoding.application.usecase;

import com.wheres.api.geocoding.application.dto.GeocodingSuggestionDTO;
import com.wheres.api.geocoding.application.dto.MapboxFeatureV6;
import com.wheres.api.geocoding.application.gateway.GeocodingGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Validated
public class SearchAddressUseCase {

    private static final Logger log = LoggerFactory.getLogger(SearchAddressUseCase.class);

    private final GeocodingGateway geocodingGateway;

    public SearchAddressUseCase(GeocodingGateway geocodingGateway) {
        this.geocodingGateway = geocodingGateway;
    }

    public Mono<List<GeocodingSuggestionDTO>> execute(String query, String country, String language, String types) {
        return geocodingGateway.search(query, country, language, types)
                .map(response -> {
                    if (response == null || response.features() == null || response.features().isEmpty()) {
                        log.info("Geocoding gateway returned an empty response for query: '{}'", query);
                        return Collections.<GeocodingSuggestionDTO>emptyList();
                    }
                    log.debug("Mapping {} features from Mapbox response for query: '{}'", response.features().size(), query);
                    return response.features().stream()
                            .map(this::mapToSuggestionDTO)
                            .collect(Collectors.toList());
                })
                .defaultIfEmpty(Collections.emptyList());
    }

    private GeocodingSuggestionDTO mapToSuggestionDTO(MapboxFeatureV6 feature) {
        var properties = feature.properties();
        return new GeocodingSuggestionDTO(
                properties.fullAddress(),
                properties.featureType(),
                properties.name(),
                properties.context()
        );
    }

}
