package com.whereslist.api.sectionCategory.infrastructure.persistence;

import com.whereslist.api.sectionCategory.domain.entity.SectionCategory;
import com.whereslist.api.sectionCategory.domain.repository.SectionCategoryRepository;
import com.whereslist.api.sectionCategory.infrastructure.mapper.SectionCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class JpaSectionCategoryRepository implements SectionCategoryRepository {
    private final SpringDataSectionCategoryRepository springDataSectionCategoryRepository;

    public JpaSectionCategoryRepository(SpringDataSectionCategoryRepository springDataSectionCategoryRepository) {
        this.springDataSectionCategoryRepository = springDataSectionCategoryRepository;
    }

    @Override
    public Optional<SectionCategory> findById(Long id) {
        return springDataSectionCategoryRepository
                .findById(id)
                .map(SectionCategoryMapper::toDomain);
    }

    @Override
    public List<SectionCategory> listByLanguageCode(String languageCode) {
        return springDataSectionCategoryRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(SectionCategoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<SectionCategory> list() {
        return springDataSectionCategoryRepository
                .findAll()
                .stream()
                .map(SectionCategoryMapper::toDomain)
                .toList();
    }
}
