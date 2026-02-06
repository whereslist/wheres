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
public class ForwardGeocodeUseCase {

    private static final Logger log = LoggerFactory.getLogger(ForwardGeocodeUseCase.class);

    private final GeocodingGateway geocodingGateway;

    public ForwardGeocodeUseCase(GeocodingGateway geocodingGateway) {
        this.geocodingGateway = geocodingGateway;
    }

    public Mono<List<GeocodingSuggestionDTO>> execute(String query, String countryCode, String regionCode, String types, String language) {
        return geocodingGateway.search(query, countryCode, regionCode, types, language)
                .map(response -> {
                    if (response == null || response.features() == null || response.features().isEmpty()) {
                        log.info("Geocoding gateway returned an empty response for query: '{}'", query);
                        return Collections.<GeocodingSuggestionDTO>emptyList();
                    }
                    log.debug("Mapping {} features from Mapbox response for query: '{}'", response.features().size(), query);
                    var features = response.features().stream();
                    if (regionCode != null && !regionCode.isBlank()) {
                        features = features.filter(f -> matchesRegion(f, regionCode));
                    }
                    return features
                            .map(this::mapToSuggestionDTO)
                            .collect(Collectors.toList());
                })
                .defaultIfEmpty(Collections.emptyList());
    }

    private boolean matchesRegion(MapboxFeatureV6 feature, String regionCode) {
        var props = feature.properties();
        if (props == null || props.context() == null || props.context().region() == null) {
            return false;
        }
        String featureRegionCode = props.context().region().regionCode();
        return featureRegionCode != null && featureRegionCode.equalsIgnoreCase(regionCode);
    }

    /**
     * Mapeia um objeto MapboxFeatureV6 para o DTO de sugestão,
     * incluindo as coordenadas de geometria.
     */
    private GeocodingSuggestionDTO mapToSuggestionDTO(MapboxFeatureV6 feature) {
        var properties = feature.properties();
        var geometry = feature.geometry();

        Double longitude = null;
        Double latitude = null;

        // Extrai as coordenadas com segurança
        if (geometry != null && "Point".equals(geometry.type()) && geometry.coordinates() != null && geometry.coordinates().size() == 2) {
            longitude = geometry.coordinates().get(0);
            latitude = geometry.coordinates().get(1);
        } else {
            log.warn("Feature '{}' is missing valid geometry or coordinates.", properties.name());
        }

        // Chama o construtor do DTO atualizado (com 6 argumentos)
        return new GeocodingSuggestionDTO(
                properties.fullAddress(),
                properties.featureType(),
                properties.name(),
                properties.context(),
                longitude,
                latitude
        );
    }

}
