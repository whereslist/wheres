package com.wheres.api.sectionCategory.infrastructure.presenter;

import com.wheres.api.sectionCategory.application.dto.SectionCategoryDTO;
import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class SectionCategoryPresenter {

    public SectionCategoryDTO toDTO(SectionCategory sectionCategory) {
        if (sectionCategory == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new SectionCategoryDTO(
                sectionCategory.getId(),
                sectionCategory.getName(currentUserLocale)
        );
    }

    public List<SectionCategoryDTO> toDTO(List<SectionCategory> sectionCategories) {
        if (sectionCategories == null || sectionCategories.isEmpty()) {
            return List.of();
        }
        return sectionCategories.stream()
                .map(this::toDTO)
                .toList();
    }
}
