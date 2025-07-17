package com.whereslist.api.sectionCategory.application.usecase;

import com.whereslist.api.sectionCategory.application.dto.SectionCategoryResponseDTO;
import com.whereslist.api.sectionCategory.domain.entity.SectionCategory;
import com.whereslist.api.sectionCategory.domain.repository.SectionCategoryRepository;
import com.whereslist.api.sectionCategory.infrastructure.mapper.SectionCategoryMapper;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
public class FindSectionCategoryByIdUseCase {
    private final SectionCategoryRepository sectionCategoryRepository;

    public FindSectionCategoryByIdUseCase(SectionCategoryRepository sectionCategoryRepository) {
        this.sectionCategoryRepository = sectionCategoryRepository;
    }

    public SectionCategory execute(Long id) {
        return sectionCategoryRepository
                .findById(id)
                .orElseThrow(() -> new RecordNotFoundException(id));
    }

    public SectionCategoryResponseDTO executeAsDTO(Long id) {
        return SectionCategoryMapper.toDTO(execute(id));
    }


}
