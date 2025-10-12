package com.wheres.api.category.infrastructure.persistence;

import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.category.infrastructure.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Validated
@Service
public class JpaCategoryRepository implements CategoryRepository {
    private final SpringDataCategoryRepository springDataCategoryRepository;
    private final CategoryMapper categoryMapper;

    public JpaCategoryRepository(SpringDataCategoryRepository springDataCategoryRepository,
                                 CategoryMapper categoryMapper) {
        this.springDataCategoryRepository = springDataCategoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return springDataCategoryRepository
                .findById(id)
                .map(categoryMapper::toDomain);
    }

    @Override
    public List<Category> list() {
        return springDataCategoryRepository
                .findAll()
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> listBySectionId(UUID sectionId) {
        return springDataCategoryRepository
                .findBySectionId(sectionId)
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> listByLanguageCode(String languageCode) {
        return springDataCategoryRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> listBySectionIdAndLanguageCode(UUID sectionId, String languageCode) {
        return springDataCategoryRepository
                .findBySectionIdAndLanguageCode(sectionId, languageCode)
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }


    @Override
    public List<Category> searchByName(String name) {
        return springDataCategoryRepository
                .findByNameContainingIgnoreCase(name)
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> searchByNameAndLanguageCode(String name, String languageCode) {
        return springDataCategoryRepository
                .findByNameContainingIgnoreCaseAndLanguageCode(name, languageCode)
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }
}
