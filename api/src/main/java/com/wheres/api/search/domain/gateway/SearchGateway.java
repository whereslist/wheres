package com.wheres.api.search.domain.gateway;

import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.entity.SearchResults;

import java.io.IOException;
import java.math.BigDecimal;

public interface SearchGateway {

    /**
     * Search across all or specific entity types.
     * @param query Search query string
     * @param page Page number for pagination
     * @param type Optional entity type: "place", "event", or "person" (null for all types)
     * @param isOpen Optional filter to show only open/closed places (null for no filter)
     * @param minRating Optional minimum rating filter (0-10)
     * @param priceRange Optional price range filter
     */
    SearchResults search(String query, int page, String type, Boolean isOpen,
                         Integer minRating, String priceRange,
                         Boolean isCommercial, Boolean isNature, Boolean isPublicSpace,
                         String eventType, String timeFilter,
                         String condition, Double minPrice, Double maxPrice, String currency,
                         String serviceMode,
                         String announcementType,
                         BigDecimal lat, BigDecimal lon, Double radiusKm,
                         String category, String sortBy) throws IOException;

    SearchPlacesResults searchPlaces(String query, int page) throws IOException;
}
