package com.wheres.api.sectionCategory.application.usecase;

import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import com.wheres.api.sectionCategory.domain.repository.SectionCategoryRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
@Service
public class FindSectionCategoryByIdUseCase {
    private final SectionCategoryRepository sectionCategoryRepository;

    public FindSectionCategoryByIdUseCase(SectionCategoryRepository sectionCategoryRepository) {
        this.sectionCategoryRepository = sectionCategoryRepository;
    }

    public SectionCategory execute(UUID id) {
        return sectionCategoryRepository
                .findById(id)
                .orElseThrow(() -> new RecordNotFoundException(id));
    }

}
