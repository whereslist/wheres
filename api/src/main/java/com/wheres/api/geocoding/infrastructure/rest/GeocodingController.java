package com.wheres.api.geocoding.infrastructure.rest;

import com.wheres.api.geocoding.application.dto.GeocodingSuggestionDTO;
import com.wheres.api.geocoding.application.usecase.SearchAddressUseCase;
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
            return Mono.just(ResponseEntity.badRequest().build());
        }

        return searchAddressUseCase.execute(q, country, language, types)
                .map(suggestions -> {
                            if (suggestions.isEmpty()) {
                                return ResponseEntity.notFound().build();
                            }
                            return ResponseEntity.ok(suggestions);
                        }
                );
    }
}