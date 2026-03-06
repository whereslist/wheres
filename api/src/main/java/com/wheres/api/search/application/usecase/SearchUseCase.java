package com.wheres.api.search.application.usecase;

import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.search.domain.gateway.SearchGateway;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;

@Service
public class SearchUseCase {

    private final SearchGateway searchGateway;

    public SearchUseCase(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    /**
     * Execute search with optional type, isOpen, rating and price range filtering.
     * @param query Search query string
     * @param page Page number for pagination
     * @param type Optional entity type: "place", "event", or "person" (null for all types)
     * @param isOpen Optional filter to show only open/closed places (null for no filter)
     * @param minRating Optional minimum rating filter (0-10)
     * @param priceRange Optional price range filter
     */
    public SearchResults execute(String query, int page, String type, Boolean isOpen,
                                  Integer minRating, String priceRange,
                                  Boolean isCommercial, Boolean isNature, Boolean isPublicSpace,
                                  String eventType, String timeFilter,
                                  String condition, Double minPrice, Double maxPrice, String currency,
                                  String serviceMode,
                                  String announcementType,
                                  BigDecimal lat, BigDecimal lon, Double radiusKm,
                                  String category, String sortBy) throws IOException {
        return searchGateway.search(query, page, type, isOpen, minRating, priceRange, isCommercial, isNature, isPublicSpace, eventType, timeFilter, condition, minPrice, maxPrice, currency, serviceMode, announcementType, lat, lon, radiusKm, category, sortBy);
    }
}