package com.wheres.api.category.application.usecase;

import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class SearchCategoryUseCase {
    private final CategoryRepository categoryRepository;

    public SearchCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> execute(String query) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return categoryRepository.searchByName(query);
        }
        return categoryRepository.searchByNameAndLanguageCode(query, languageCodeLocale);
    }

}
