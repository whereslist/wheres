package com.wheres.api.search.infrastructure.rest;

import com.wheres.api.search.application.dto.SearchResponseDTO;
import com.wheres.api.search.application.usecase.SearchUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchUseCase searchUseCase;

    public SearchController(SearchUseCase searchUseCase) {
        this.searchUseCase = searchUseCase;
    }

    @GetMapping("/public/search")
    public SearchResponseDTO autoSuggestionSearch(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p") int page) throws IOException {
        return searchUseCase.execute(query, page);
    }
}
