package com.wheres.api.geocoding.infrastructure.rest;

import com.wheres.api.geocoding.application.dto.GeocodingSuggestionDTO;
import com.wheres.api.geocoding.application.usecase.ForwardGeocodeUseCase;
import com.wheres.api.geocoding.application.usecase.ReverseGeocodeUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/public/geocoding")
public class GeocodingController {

    private static final Logger log = LoggerFactory.getLogger(GeocodingController.class);

    private final ForwardGeocodeUseCase forwardGeocodeUseCase;
    private final ReverseGeocodeUseCase reverseGeocodeUseCase;
    public GeocodingController(ForwardGeocodeUseCase forwardGeocodeUseCase, ReverseGeocodeUseCase reverseGeocodeUseCase) {
        this.forwardGeocodeUseCase = forwardGeocodeUseCase;
        this.reverseGeocodeUseCase = reverseGeocodeUseCase;
    }

    @GetMapping("/forward")
    public Mono<ResponseEntity<List<GeocodingSuggestionDTO>>> forwardGeocoding(
            @RequestParam String q,
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) String regionCode,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String types
    ) {
        if (q == null || q.isBlank()) {
            log.warn("Received address search request with empty query.");
            return Mono.just(ResponseEntity.badRequest().build());
        }

        log.info("Starting address search for query='{}', countryCode='{}', regionCode='{}, language='{}', types='{}'", q, countryCode, regionCode, language, types);
        return forwardGeocodeUseCase.execute(q, countryCode, regionCode, language, types)
                .map(suggestions -> {
                            if (suggestions.isEmpty()) {
                                log.info("No suggestions found for query: '{}'", q);
                                return ResponseEntity.notFound().build();
                            }
                            log.info("Returning {} suggestions for query: '{}'", suggestions.size(), q);
                            return ResponseEntity.ok(suggestions);
                        }
                );
    }

    @GetMapping("/reverse")
    public Mono<ResponseEntity<List<GeocodingSuggestionDTO>>> reverseGeocoding(
            @RequestParam Double longitude,
            @RequestParam Double latitude,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String types
    ) {
        if (longitude == null || latitude == null) {
            log.warn("Received reverse geocode request with missing coordinates.");
            return Mono.just(ResponseEntity.badRequest().build());
        }

        log.info("Starting reverse geocode for coords=[{},{}], country='{}', language='{}', types='{}'",
                longitude, latitude, country, language, types);

        return reverseGeocodeUseCase.execute(longitude, latitude, country, language, types)
                .map(suggestions -> {
                    if (suggestions.isEmpty()) {
                        log.info("No suggestions found for coords: [{},{}]", longitude, latitude);
                        return ResponseEntity.notFound().build();
                    }
                    log.info("Returning {} suggestions for coords: [{},{}]", suggestions.size(), longitude, latitude);
                    return ResponseEntity.ok(suggestions);
                });
    }
}
