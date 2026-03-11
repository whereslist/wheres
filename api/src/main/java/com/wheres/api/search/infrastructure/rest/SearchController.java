package com.wheres.api.search.infrastructure.rest;

import com.wheres.api.search.application.dto.SearchGeneralResponseDTO;
import com.wheres.api.search.application.dto.SearchPlacesResponseDTO;
import com.wheres.api.search.application.dto.SuggestionResponseDTO;
import com.wheres.api.search.application.usecase.SearchUseCase;
import com.wheres.api.search.application.usecase.SearchPlacesUseCase;
import com.wheres.api.search.application.usecase.SearchEventsUseCase;
import com.wheres.api.search.application.dto.SearchEventsResponseDTO;
import com.wheres.api.search.application.usecase.SuggestUseCase;
import com.wheres.api.search.infrastructure.presenter.SearchPresenter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchUseCase searchUseCase;
    private final SearchPlacesUseCase searchPlacesUseCase;
    private final SearchEventsUseCase searchEventsUseCase;
    private final SuggestUseCase suggestUseCase;
    private final SearchPresenter searchPresenter;


    public SearchController(SearchUseCase searchUseCase, SearchPlacesUseCase searchPlacesUseCase, SearchEventsUseCase searchEventsUseCase, SuggestUseCase suggestUseCase, SearchPresenter searchPresenter) {
        this.searchUseCase = searchUseCase;
        this.searchPlacesUseCase = searchPlacesUseCase;
        this.searchEventsUseCase = searchEventsUseCase;
        this.suggestUseCase = suggestUseCase;
        this.searchPresenter = searchPresenter;
    }

    /**
     * General search endpoint with optional type filtering.
     * @param query Search query string
     * @param page Page number for pagination (0-indexed)
     * @param type Optional entity type filter: "place", "event", or "person"
     * @param isOpen Optional filter to show only open places (only applies when type=place or no type)
     * @param minRating Optional minimum rating filter (1-5, only applies to places)
     * @param priceRange Optional price range filter (CHEAP, ECONOMICAL, FAIR, REFINED, HIGH_STANDARD)
     */
    @GetMapping("/public/search")
    public SearchGeneralResponseDTO autoSuggestionSearch(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(name = "p", defaultValue = "0") int page,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "isOpen", required = false) Boolean isOpen,
            @RequestParam(name = "minRating", required = false) Integer minRating,
            @RequestParam(name = "priceRange", required = false) String priceRange,
            @RequestParam(name = "isCommercial", required = false) Boolean isCommercial,
            @RequestParam(name = "isNature", required = false) Boolean isNature,
            @RequestParam(name = "isPublicSpace", required = false) Boolean isPublicSpace,
            @RequestParam(name = "eventType", required = false) String eventType,
            @RequestParam(name = "timeFilter", required = false) String timeFilter,
            @RequestParam(name = "condition", required = false) String condition,
            @RequestParam(name = "minPrice", required = false) Double minPrice,
            @RequestParam(name = "maxPrice", required = false) Double maxPrice,
            @RequestParam(name = "currency", required = false) String currency,
            @RequestParam(name = "serviceMode", required = false) String serviceMode,
            @RequestParam(name = "announcementType", required = false) String announcementType,
            @RequestParam(name = "lat", required = false) BigDecimal lat,
            @RequestParam(name = "lon", required = false) BigDecimal lon,
            @RequestParam(name = "radiusKm", required = false) Double radiusKm,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "sortBy", required = false) String sortBy) throws IOException {
        var searchResults = searchUseCase.execute(query, page, type, isOpen, minRating, priceRange, isCommercial, isNature, isPublicSpace, eventType, timeFilter, condition, minPrice, maxPrice, currency, serviceMode, announcementType, lat, lon, radiusKm, category, sortBy);
        return searchPresenter.toGeneralDTO(searchResults);
    }

    /**
     * Fast suggestion endpoint for autocomplete dropdowns.
     * Returns max 8 results (max 2 per type) with minimal fields + contextHint.
     */
    @GetMapping("/public/search/suggest")
    public SuggestionResponseDTO suggest(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(name = "lat", required = false) BigDecimal lat,
            @RequestParam(name = "lon", required = false) BigDecimal lon) throws IOException {
        return suggestUseCase.execute(query, lat, lon);
    }

    @GetMapping("/public/search/places")
    public SearchPlacesResponseDTO searchPlaces(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p", defaultValue = "0") int page) throws IOException {
        var searchResults = searchPlacesUseCase.execute(query, page);
        return searchPresenter.toPlacesDTO(searchResults);
    }

    @GetMapping("/public/search/events")
    public SearchEventsResponseDTO searchEvents(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p", defaultValue = "0") int page) throws IOException {
        var searchResults = searchEventsUseCase.execute(query, page);
        return searchPresenter.toEventsDTO(searchResults);
    }

}
