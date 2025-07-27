package com.wheres.api.search.application.usecase;

import com.wheres.api.search.application.dto.SearchResponseDTO;
import com.wheres.api.search.domain.gateway.SearchGateway;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class SearchUseCase {

    private final SearchGateway searchGateway;

    public SearchUseCase(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public SearchResponseDTO execute(String query, int page) throws IOException {
        return searchGateway.search(query, page);
    }
}