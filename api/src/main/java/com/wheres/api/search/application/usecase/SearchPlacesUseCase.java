package com.wheres.api.search.application.usecase;

import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.gateway.SearchGateway;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class SearchPlacesUseCase {

    private final SearchGateway searchGateway;

    public SearchPlacesUseCase(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public SearchPlacesResults execute(String query, int page) throws IOException {
        return searchGateway.searchPlaces(query, page);
    }
}