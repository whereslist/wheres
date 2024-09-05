package com.whereslist.api.search;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/public/search")
    public List<DocumentResponseDTO> searchWithAutoSuggestion(@RequestParam String query, @RequestParam int page) throws IOException {
        return searchService.search(query, page);
    }
}
