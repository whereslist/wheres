package com.whereslist.api.categoryDivision.control;

import com.whereslist.api.categoryDivision.boundary.CategoryDivisionResponseDTO;
import com.whereslist.api.categoryDivision.boundary.CategoryDivisionService;
import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import com.whereslist.api.categorySection.control.CategorySectionRepository;
import com.whereslist.api.categorySection.entity.CategorySection;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class CategoryDivisionServiceImpl implements CategoryDivisionService {

    private final CategoryDivisionRepository categoryDivisionRepository;
    private final CategorySectionRepository categorySectionRepository;
    private final CategoryDivisionResponseMapper categoryDivisionResponseMapper;

    public CategoryDivisionServiceImpl(CategoryDivisionRepository categoryDivisionRepository,
                                       CategorySectionRepository categorySectionRepository,
                                       CategoryDivisionResponseMapper categoryDivisionResponseMapper) {
        this.categoryDivisionRepository = categoryDivisionRepository;
        this.categorySectionRepository = categorySectionRepository;
        this.categoryDivisionResponseMapper = categoryDivisionResponseMapper;
    }

    @Override
    public List<CategoryDivisionResponseDTO> list() {
        return categoryDivisionRepository.findAll().stream().map(categoryDivisionResponseMapper::toDTO).toList();
    }

    @Override
    public List<CategoryDivisionResponseDTO> listByLanguage() {

        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return list();
        }

        return categoryDivisionRepository.findByLanguageCodeForTextTranslations(localeFull).stream()
                .map(categoryDivisionResponseMapper::toDTO).toList();
    }

    @Override
    public List<CategoryDivisionResponseDTO> listByCategorySectionAndLanguage(Long sectionId) {
        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return list();
        }

        CategorySection categorySection = categorySectionRepository.findById(sectionId)
                .orElseThrow(() -> new RecordNotFoundException(sectionId));

        return categoryDivisionRepository.findByCategorySectionAndLanguageCodeForTextTranslations(categorySection, localeFull).stream()
                .map(categoryDivisionResponseMapper::toDTO).toList();
    }

    @Override
    public CategoryDivision findById(Long id) {
        return categoryDivisionRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }
}
