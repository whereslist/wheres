package com.whereslist.api.categorySection.control;

import com.whereslist.api.categorySection.boundary.CategorySectionResponseDTO;
import com.whereslist.api.categorySection.boundary.CategorySectionService;
import com.whereslist.api.categorySection.entity.CategorySection;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class CategorySectionServiceImpl implements CategorySectionService {

    private final CategorySectionRepository categorySectionRepository;
    private final CategorySectionResponseMapper categorySectionResponseMapper;

    public CategorySectionServiceImpl(CategorySectionRepository categorySectionRepository,
                                      CategorySectionResponseMapper categorySectionResponseMapper) {
        this.categorySectionRepository = categorySectionRepository;
        this.categorySectionResponseMapper = categorySectionResponseMapper;
    }

    @Override
    public List<CategorySectionResponseDTO> list() {
        return categorySectionRepository.findAll().stream().map(categorySectionResponseMapper::toDTO).toList();
    }

    @Override
    public List<CategorySectionResponseDTO> listByLanguage() {

        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return list();
        }

        return categorySectionRepository.findByLanguageCodeForTextTranslations(localeFull).stream()
                .map(categorySectionResponseMapper::toDTO).toList();
    }

    @Override
    public CategorySection findById(Long id) {
        return categorySectionRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }
}
