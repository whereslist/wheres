package com.wheres.api.category.infrastructure.rest;

import com.wheres.api.category.application.dto.CategoryResponseDTO;
import com.wheres.api.category.application.usecase.ListCategoryByLanguageUseCase;
import com.wheres.api.category.application.usecase.ListCategoryBySectionIdAndLanguageUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/categories")
public class CategoryController {
    private final ListCategoryByLanguageUseCase listCategoryByLanguageUseCase;
    private final ListCategoryBySectionIdAndLanguageUseCase listCategoryBySectionIdAndLanguageUseCase;

    public CategoryController(ListCategoryByLanguageUseCase listCategoryByLanguageUseCase,
                              ListCategoryBySectionIdAndLanguageUseCase listCategoryBySectionIdAndLanguageUseCase) {
        this.listCategoryByLanguageUseCase = listCategoryByLanguageUseCase;
        this.listCategoryBySectionIdAndLanguageUseCase = listCategoryBySectionIdAndLanguageUseCase;
    }

    @GetMapping
    public List<CategoryResponseDTO> listByLanguage() {
        return listCategoryByLanguageUseCase.executeAsDto();
    }

    @GetMapping("/by-section/{sectionId}")
    public List<CategoryResponseDTO> listByDivisionAndLanguage(@PathVariable Long sectionId) {
        return listCategoryBySectionIdAndLanguageUseCase.executeAsDto(sectionId);
    }

}
