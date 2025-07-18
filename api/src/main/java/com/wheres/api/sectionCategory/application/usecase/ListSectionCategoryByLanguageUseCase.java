package com.wheres.api.sectionCategory.application.usecase;

import com.wheres.api.sectionCategory.application.dto.SectionCategoryResponseDTO;
import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import com.wheres.api.sectionCategory.domain.repository.SectionCategoryRepository;
import com.wheres.api.sectionCategory.infrastructure.mapper.SectionCategoryMapper;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListSectionCategoryByLanguageUseCase {
    private final SectionCategoryRepository sectionCategoryRepository;

    public ListSectionCategoryByLanguageUseCase(SectionCategoryRepository sectionCategoryRepository) {
        this.sectionCategoryRepository = sectionCategoryRepository;
    }

    public List<SectionCategory> execute() {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return sectionCategoryRepository.list();
        }
        return sectionCategoryRepository.listByLanguageCode(languageCodeLocale);
    }

    public List<SectionCategoryResponseDTO> executeAsDto() {
        return execute()
                .stream()
                .map(SectionCategoryMapper::toDTO)
                .toList();
    }

}
