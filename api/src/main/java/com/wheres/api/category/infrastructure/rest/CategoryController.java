package com.wheres.api.category.infrastructure.rest;

import com.wheres.api.category.application.dto.CategoryDTO;
import com.wheres.api.category.application.usecase.ListCategoryByLanguageUseCase;
import com.wheres.api.category.application.usecase.ListCategoryBySectionIdAndLanguageUseCase;
import com.wheres.api.category.application.usecase.SearchCategoryUseCase;
import com.wheres.api.category.infrastructure.presenter.CategoryPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/categories")
public class CategoryController {
    private final ListCategoryByLanguageUseCase listCategoryByLanguageUseCase;
    private final ListCategoryBySectionIdAndLanguageUseCase listCategoryBySectionIdAndLanguageUseCase;
    private final SearchCategoryUseCase searchCategoryUseCase;
    private final CategoryPresenter categoryPresenter;


    public CategoryController(ListCategoryByLanguageUseCase listCategoryByLanguageUseCase,
                              ListCategoryBySectionIdAndLanguageUseCase listCategoryBySectionIdAndLanguageUseCase,
                              SearchCategoryUseCase searchCategoryUseCase,
                              CategoryPresenter categoryPresenter) {
        this.listCategoryByLanguageUseCase = listCategoryByLanguageUseCase;
        this.listCategoryBySectionIdAndLanguageUseCase = listCategoryBySectionIdAndLanguageUseCase;
        this.searchCategoryUseCase = searchCategoryUseCase;
        this.categoryPresenter = categoryPresenter;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDTO>> listByLanguage() {
        var categoriesDomain = listCategoryByLanguageUseCase.execute();
        var dto = categoryPresenter.toDTO(categoriesDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CategoryDTO>> searchByName(@RequestParam String query) {
        var categoriesDomain = searchCategoryUseCase.execute(query);
        var dto = categoryPresenter.toDTO(categoriesDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/by-section/{sectionId}")
    public ResponseEntity<List<CategoryDTO>> listByDivisionAndLanguage(@PathVariable UUID sectionId) {
        var categoriesDomain = listCategoryBySectionIdAndLanguageUseCase.execute(sectionId);
        var dto = categoryPresenter.toDTO(categoriesDomain);
        return ResponseEntity.ok(dto);
    }

}
