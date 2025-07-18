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
public class ListCategoryBySectionIdAndLanguageUseCase {
    private final CategoryRepository categoryRepository;

    public ListCategoryBySectionIdAndLanguageUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> execute(Long sectionId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return categoryRepository.listBySectionId(sectionId);
        }
        return categoryRepository.listBySectionIdAndLanguageCode(sectionId, languageCodeLocale);
    }

    public List<CategoryResponseDTO> executeAsDto(Long sectionId) {
        return this.execute(sectionId)
                .stream()
                .map(CategoryMapper::toDTO)
                .toList();
    }
}
