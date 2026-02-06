package com.wheres.api.geocoding.infrastructure.gateway;

import com.wheres.api.geocoding.application.dto.MapboxResponseV6;
import com.wheres.api.geocoding.application.gateway.GeocodingGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Component
public class MapboxClient implements GeocodingGateway {

    private static final Logger log = LoggerFactory.getLogger(MapboxClient.class);

    private final WebClient webClient;
    private final String accessToken;

    public MapboxClient(WebClient.Builder webClientBuilder,
                        @Value("${mapbox.api.url}") String baseUrl,
                        @Value("${mapbox.api.token}") String accessToken) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(40));

        this.webClient = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl(baseUrl)
                .build();
        this.accessToken = accessToken;
    }

    public Mono<MapboxResponseV6> search(String query, String countryCode, String regionCode, String types, String language) {
        final String effectiveTypes = (types != null && !types.isBlank())
                ? types
                : "country,region,postcode,district,place,locality,neighborhood,street,address";

        return this.webClient.get()
                .uri(uriBuilder -> {
                            uriBuilder.path("/forward")
                                    .queryParam("q", query)
                                    .queryParam("autocomplete", false)
                                    .queryParam("access_token", this.accessToken)
                                    .queryParam("types", effectiveTypes);
                            if (countryCode != null && !countryCode.isBlank()) {
                                uriBuilder.queryParam("country", countryCode);
                            }
                            if (regionCode != null && !regionCode.isBlank()) {
                                uriBuilder.queryParam("region", regionCode);
                            }
                            if (language != null && !language.isBlank()) {
                                uriBuilder.queryParam("language", language);
                            }
                            return uriBuilder.build();
                        }
                )
                .retrieve()
                .bodyToMono(MapboxResponseV6.class)
                .doOnSubscribe(subscription -> log.info("Sending geocoding request to Mapbox with query: '{}'", query))
                .doOnError(WebClientResponseException.class, ex ->
                        log.error("Error in Mapbox API response. Status: {}, Body: {}",
                                ex.getStatusCode(), ex.getResponseBodyAsString(), ex)
                )
                .doOnError(ex -> !(ex instanceof WebClientResponseException), ex ->
                        log.error("Communication error with Mapbox API. Query: '{}'", query, ex)
                );
    }

    @Override
    public Mono<MapboxResponseV6> reverse(Double longitude, Double latitude, String country, String types, String language) {
        final String effectiveTypes = (types != null && !types.isBlank())
                ? types
                : "country,region,postcode,district,place,locality,neighborhood,street,address";

        return this.webClient.get()
                .uri(uriBuilder -> {
                            uriBuilder.path("/reverse")
                                    .queryParam("longitude", longitude.toString())
                                    .queryParam("latitude", latitude.toString())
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
                .bodyToMono(MapboxResponseV6.class)
                .doOnSubscribe(subscription -> log.info("Sending reverse geocoding request to Mapbox with coords: [{},{}]", longitude, latitude))
                .doOnError(WebClientResponseException.class, ex ->
                        log.error("Error in Mapbox API response. Status: {}, Body: {}",
                                ex.getStatusCode(), ex.getResponseBodyAsString(), ex)
                )
                .doOnError(ex -> !(ex instanceof WebClientResponseException), ex ->
                        log.error("Communication error with Mapbox API. Coords: [{},{}]", longitude, latitude, ex)
                );
    }
}
