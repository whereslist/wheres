package com.wheres.api.geocoding.infrastructure.rest;

import com.wheres.api.geocoding.application.dto.GeocodingSuggestionDTO;
import com.wheres.api.geocoding.application.usecase.SearchAddressUseCase;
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

    private final SearchAddressUseCase searchAddressUseCase;

    public GeocodingController(SearchAddressUseCase searchAddressUseCase) {
        this.searchAddressUseCase = searchAddressUseCase;
    }

    @GetMapping("/search")
    public Mono<ResponseEntity<List<GeocodingSuggestionDTO>>> searchAddress(
            @RequestParam String q,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String types
    ) {
        if (q == null || q.isBlank()) {
            log.warn("Received address search request with empty query.");
            return Mono.just(ResponseEntity.badRequest().build());
        }

        log.info("Starting address search for query='{}', country='{}', language='{}', types='{}'", q, country, language, types);
        return searchAddressUseCase.execute(q, country, language, types)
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
}
