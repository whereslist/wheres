package com.wheres.api.search.application.usecase;

import com.wheres.api.search.domain.entity.SearchEventsResults;
import com.wheres.api.search.domain.gateway.SearchGateway;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class SearchEventsUseCase {

    private final SearchGateway searchGateway;

    public SearchEventsUseCase(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public SearchEventsResults execute(String query, int page) throws IOException {
        return searchGateway.searchEvents(query, page);
    }
}
