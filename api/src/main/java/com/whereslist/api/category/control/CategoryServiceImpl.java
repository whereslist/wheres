package com.whereslist.api.category.control;

import com.whereslist.api.category.boundary.CategoryResponseDTO;
import com.whereslist.api.category.boundary.CategoryService;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.categoryDivision.boundary.CategoryDivisionService;
import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryDivisionService divisionService;
    private final CategoryResponseMapper categoryResponseMapper;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryDivisionService divisionService, CategoryResponseMapper categoryResponseMapper) {
        this.categoryRepository = categoryRepository;
        this.divisionService = divisionService;
        this.categoryResponseMapper = categoryResponseMapper;
    }

    @Override
    public List<CategoryResponseDTO> list() {
        return categoryRepository.findAll().stream().map(categoryResponseMapper::toDTO).toList();
    }

    @Override
    public List<CategoryResponseDTO> listByLanguage() {

        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return list();
        }

        return categoryRepository.findByLanguageCodeForTextTranslations(localeFull).stream()
                .map(categoryResponseMapper::toDTO).toList();
    }

    @Override
    public List<CategoryResponseDTO> listByDivisionAndLanguage(Long divisionId) {

        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return list();
        }

        CategoryDivision division = divisionService.findById(divisionId);

        return categoryRepository.findByDivisionAndLanguageCodeForTextTranslations(division, localeFull).stream()
                .map(categoryResponseMapper::toDTO).toList();
    }

    @Override
    public Category findById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }
}
