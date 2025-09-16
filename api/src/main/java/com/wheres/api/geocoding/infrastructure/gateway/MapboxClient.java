package com.wheres.api.geocoding.infrastructure.gateway;

import com.wheres.api.geocoding.application.dto.MapboxResponseV6;
import com.wheres.api.geocoding.application.gateway.GeocodingGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class MapboxClient implements GeocodingGateway {

    private final WebClient webClient;
    private final String accessToken;

    public MapboxClient(WebClient.Builder webClientBuilder,
                        @Value("${mapbox.api.url}") String baseUrl,
                        @Value("${mapbox.api.token}") String accessToken) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.accessToken = accessToken;
    }

    public Mono<MapboxResponseV6> search(String query) {
        return this.webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/forward")
                        .queryParam("q", query)
                        .queryParam("access_token", this.accessToken)
                        .queryParam("types", "country,region,district,place,postcode,locality,neighborhood,address")
                        .build())
                .retrieve()
                .bodyToMono(MapboxResponseV6.class);
    }
}