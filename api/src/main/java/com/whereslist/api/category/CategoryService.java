package com.whereslist.api.category;

import com.whereslist.api.category.control.CategoryRepository;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.categoryDivision.boundary.CategoryDivisionService;
import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryDivisionService divisionService;

    public CategoryService(CategoryRepository categoryRepository, CategoryDivisionService divisionService) {
        this.categoryRepository = categoryRepository;
        this.divisionService = divisionService;
    }

    public Category getByLanguageAndCategoryId(String languageCode, Long categoryId) {
        return categoryRepository.findByTextTranslationsLanguageLanguageCodeAndCategoryId(languageCode, categoryId);
    }

    public Page<Category> listPageable(@NonNull Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    public List<Category> list() {
        return categoryRepository.findAll();
    }

    public List<Category> listByLanguage(String languageCode) {
        return categoryRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
    }

    public List<Category> listByDivision(@NonNull Long divisionId) {
        CategoryDivision division = divisionService.findById(divisionId);
        return categoryRepository.findByDivision(division);
    }

    public List<Category> listByDivisionAndLanguage(@NonNull Long divisionId, String languageCode) {
        CategoryDivision division = divisionService.findById(divisionId);
        return categoryRepository.findByDivisionAndTextTranslationsLanguageLanguageCode(division, languageCode);
    }

    public Category findById(@NonNull Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }
}
