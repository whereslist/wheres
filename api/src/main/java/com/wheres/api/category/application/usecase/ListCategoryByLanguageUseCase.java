package com.wheres.api.category.application.usecase;

import com.wheres.api.category.application.dto.CategoryResponseDTO;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.category.infrastructure.mapper.CategoryMapper;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class ListCategoryByLanguageUseCase {
    private final CategoryRepository categoryRepository;

    public ListCategoryByLanguageUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> execute() {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return categoryRepository.list();
        }
        return categoryRepository.listByLanguageCode(languageCodeLocale);
    }

    public List<CategoryResponseDTO> executeAsDto() {
        return this.execute()
                .stream()
                .map(CategoryMapper::toDTO)
                .toList();
    }
}
