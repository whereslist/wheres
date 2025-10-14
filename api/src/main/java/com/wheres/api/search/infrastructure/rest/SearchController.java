package com.wheres.api.search.infrastructure.rest;

import com.wheres.api.search.application.dto.SearchGeneralResponseDTO;
import com.wheres.api.search.application.dto.SearchPlacesResponseDTO;
import com.wheres.api.search.application.usecase.SearchPlacesUseCase;
import com.wheres.api.search.application.usecase.SearchUseCase;
import com.wheres.api.search.infrastructure.presenter.SearchPresenter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchUseCase searchUseCase;
    private final SearchPlacesUseCase searchPlacesUseCase;
    private final SearchPresenter searchPresenter;

    public SearchController(SearchUseCase searchUseCase, SearchPlacesUseCase searchPlacesUseCase, SearchPresenter searchPresenter) {
        this.searchUseCase = searchUseCase;
        this.searchPlacesUseCase = searchPlacesUseCase;
        this.searchPresenter = searchPresenter;
    }

    @GetMapping("/public/search")
    public SearchGeneralResponseDTO autoSuggestionSearch(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p", defaultValue = "0") int page) throws IOException {
        var searchResults = searchUseCase.execute(query, page);
        return searchPresenter.toGeneralDTO(searchResults);
    }

    @GetMapping("/public/places")
    public SearchPlacesResponseDTO searchPlaces(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "p", defaultValue = "0") int page) throws IOException {
        var searchResults = searchPlacesUseCase.execute(query, page);
        return searchPresenter.toPlacesDTO(searchResults);
    }

}
