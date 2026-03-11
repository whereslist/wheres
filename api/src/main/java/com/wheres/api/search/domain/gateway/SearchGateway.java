package com.wheres.api.search.domain.gateway;

import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.search.domain.entity.SearchEventsResults;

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

    SearchEventsResults searchEvents(String query, int page) throws IOException;

    /**
     * Fast suggestion search for autocomplete dropdowns.
     * Searches on the name field only, returns up to 16 raw results for diversity picking.
     * Applies geo-boost if lat/lon are provided.
     */
    SearchResults suggest(String query, BigDecimal lat, BigDecimal lon) throws IOException;
}
