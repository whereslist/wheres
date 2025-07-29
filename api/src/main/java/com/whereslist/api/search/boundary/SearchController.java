package com.whereslist.api.search.boundary;

import com.whereslist.api.search.entity.SearchResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/public/search")
    public SearchResponseDTO autoSuggestionSearch(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p") int page) throws IOException {
        return searchService.search(query, page);
    }
}
