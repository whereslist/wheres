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
public class ReverseGeocodeUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReverseGeocodeUseCase.class);

    private final GeocodingGateway geocodingGateway;

    public ReverseGeocodeUseCase(GeocodingGateway geocodingGateway) {
        this.geocodingGateway = geocodingGateway;
    }

    public Mono<List<GeocodingSuggestionDTO>> execute(Double longitude, Double latitude, String country, String types, String language) {
        return geocodingGateway.reverse(longitude, latitude, country, types, language)
                .map(response -> {
                    if (response == null || response.features() == null || response.features().isEmpty()) {
                        log.info("Geocoding gateway returned an empty response for coords: [{},{}]", longitude, latitude);
                        return Collections.<GeocodingSuggestionDTO>emptyList();
                    }
                    log.debug("Mapping {} features from Mapbox response for coords: [{},{}]", response.features().size(), longitude, latitude);
                    return response.features().stream()
                            .map(this::mapToSuggestionDTO)
                            .collect(Collectors.toList());
                })
                .defaultIfEmpty(Collections.emptyList());
    }

    /**
     * Mapeia um objeto MapboxFeatureV6 para o DTO de sugestão,
     * incluindo as coordenadas de geometria.
     */
    private GeocodingSuggestionDTO mapToSuggestionDTO(MapboxFeatureV6 feature) {
        var properties = feature.properties();
        var geometry = feature.geometry(); // Assumindo que MapboxFeatureV6 agora tem geometry()

        Double featureLongitude = null;
        Double featureLatitude = null;

        // Extrai as coordenadas com segurança
        if (geometry != null && "Point".equals(geometry.type()) && geometry.coordinates() != null && geometry.coordinates().size() == 2) {
            featureLongitude = geometry.coordinates().get(0);
            featureLatitude = geometry.coordinates().get(1);
        } else {
            log.warn("Feature '{}' (reverse geocode) is missing valid geometry or coordinates.", properties.name());
        }

        // Chama o construtor do DTO atualizado (com 6 argumentos)
        return new GeocodingSuggestionDTO(
                properties.fullAddress(),
                properties.featureType(),
                properties.name(),
                properties.context(),
                featureLongitude, // Passa a longitude extraída
                featureLatitude   // Passa a latitude extraída
        );
    }
}