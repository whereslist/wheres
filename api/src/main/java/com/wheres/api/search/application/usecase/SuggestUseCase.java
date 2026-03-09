package com.wheres.api.search.application.usecase;

import com.wheres.api.search.application.dto.SuggestionResponseDTO;
import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.search.domain.gateway.SearchGateway;
import com.wheres.api.search.infrastructure.presenter.SuggestionPresenter;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;

@Service
public class SuggestUseCase {

    private final SearchGateway searchGateway;
    private final SuggestionPresenter suggestionPresenter;

    public SuggestUseCase(SearchGateway searchGateway, SuggestionPresenter suggestionPresenter) {
        this.searchGateway = searchGateway;
        this.suggestionPresenter = suggestionPresenter;
    }

    public SuggestionResponseDTO execute(String query, BigDecimal lat, BigDecimal lon) throws IOException {
        if (query == null || query.trim().isEmpty()) {
            return new SuggestionResponseDTO(java.util.List.of());
        }
        SearchResults results = searchGateway.suggest(query.trim(), lat, lon);
        return suggestionPresenter.toDTO(results);
    }
}
