package com.wheres.api.geocoding.infrastructure.gateway;

import com.wheres.api.geocoding.application.dto.MapboxResponseV6;
import com.wheres.api.geocoding.application.gateway.GeocodingGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;


import java.time.Duration;

@Component
public class MapboxClient implements GeocodingGateway {

    private final WebClient webClient;
    private final String accessToken;

    public MapboxClient(WebClient.Builder webClientBuilder,
                        @Value("${mapbox.api.url}") String baseUrl,
                        @Value("${mapbox.api.token}") String accessToken) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(10));

        this.webClient = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(httpClient)) // <-- Adiciona o client com timeout
                .baseUrl(baseUrl)
                .build();
        this.accessToken = accessToken;
    }

    public Mono<MapboxResponseV6> search(String query, String country, String language, String types) {
        final String effectiveTypes = (types != null && !types.isBlank())
                ? types
                : "country,region,postcode,district,place,locality,neighborhood,street,address";

        return this.webClient.get()
                .uri(uriBuilder -> {
                            uriBuilder.path("/forward")
                                    .queryParam("q", query)
                                    .queryParam("access_token", this.accessToken)
                                    .queryParam("types", effectiveTypes);
                            if (country != null && !country.isBlank()) {
                                uriBuilder.queryParam("country", country);
                            }
                            if (language != null && !language.isBlank()) {
                                uriBuilder.queryParam("language", language);
                            }
                            return uriBuilder.build();
                        }
                )
                .retrieve()
                .bodyToMono(MapboxResponseV6.class);
    }
}