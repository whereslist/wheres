package com.wheres.api.sectionCategory.infrastructure.persistence;

import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import com.wheres.api.sectionCategory.domain.repository.SectionCategoryRepository;
import com.wheres.api.sectionCategory.infrastructure.mapper.SectionCategoryMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaSectionCategoryRepository implements SectionCategoryRepository {
    private final SpringDataSectionCategoryRepository springDataSectionCategoryRepository;
    private final SectionCategoryMapper sectionCategoryMapper;

    public JpaSectionCategoryRepository(SpringDataSectionCategoryRepository springDataSectionCategoryRepository,
                                        SectionCategoryMapper sectionCategoryMapper) {
        this.springDataSectionCategoryRepository = springDataSectionCategoryRepository;
        this.sectionCategoryMapper = sectionCategoryMapper;
    }

    @Override
    public Optional<SectionCategory> findById(UUID id) {
        return springDataSectionCategoryRepository
                .findById(id)
                .map(sectionCategoryMapper::toDomain);
    }

    @Override
    public List<SectionCategory> listByLanguageCode(String languageCode) {
        return springDataSectionCategoryRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(sectionCategoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<SectionCategory> list() {
        return springDataSectionCategoryRepository
                .findAll()
                .stream()
                .map(sectionCategoryMapper::toDomain)
                .toList();
    }
}
