package com.wheres.api.geocoding.application.usecase;

import com.wheres.api.geocoding.application.dto.GeocodingSuggestionDTO;
import com.wheres.api.geocoding.application.dto.MapboxFeatureV6;
import com.wheres.api.geocoding.application.gateway.GeocodingGateway;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Validated
public class SearchAddressUseCase {
    private final GeocodingGateway geocodingGateway;


    public SearchAddressUseCase(GeocodingGateway geocodingGateway) {
        this.geocodingGateway = geocodingGateway;
    }

    public Mono<List<GeocodingSuggestionDTO>> execute(String query, String country, String language, String types) {
        return geocodingGateway.search(query, country, language, types)
                .map(response -> {
                    if (response == null || response.features().isEmpty()) {
                        return Collections.<GeocodingSuggestionDTO>emptyList();
                    }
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
