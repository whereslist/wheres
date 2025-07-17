package com.whereslist.api.search.infrastructure.rest;

import com.whereslist.api.search.application.dto.SearchResponseDTO;
import com.whereslist.api.search.domain.repository.SearchRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchRepository searchRepository;

    public SearchController(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    @GetMapping("/public/search")
    public SearchResponseDTO autoSuggestionSearch(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p") int page) throws IOException {
        return searchRepository.search(query, page);
    }
}
