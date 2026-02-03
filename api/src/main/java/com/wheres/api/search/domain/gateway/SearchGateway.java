package com.wheres.api.search.domain.gateway;

import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.entity.SearchResults;

import java.io.IOException;

public interface SearchGateway {

    /**
     * Search across all or specific entity types.
     * @param query Search query string
     * @param page Page number for pagination
     * @param type Optional entity type: "place", "event", or "person" (null for all types)
     */
    SearchResults search(String query, int page, String type) throws IOException;

    SearchPlacesResults searchPlaces(String query, int page) throws IOException;
}
