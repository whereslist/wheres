package com.wheres.api.search.application.usecase;

import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.search.domain.gateway.SearchGateway;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class SearchUseCase {

    private final SearchGateway searchGateway;

    public SearchUseCase(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    /**
     * Execute search with optional type and isOpen filtering.
     * @param query Search query string
     * @param page Page number for pagination
     * @param type Optional entity type: "place", "event", or "person" (null for all types)
     * @param isOpen Optional filter to show only open/closed places (null for no filter)
     */
    public SearchResults execute(String query, int page, String type, Boolean isOpen) throws IOException {
        return searchGateway.search(query, page, type, isOpen);
    }
}