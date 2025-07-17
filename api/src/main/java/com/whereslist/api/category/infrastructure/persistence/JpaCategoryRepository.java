package com.whereslist.api.category.infrastructure.persistence;

import com.whereslist.api.category.domain.entity.Category;
import com.whereslist.api.category.domain.repository.CategoryRepository;
import com.whereslist.api.category.infrastructure.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class JpaCategoryRepository implements CategoryRepository {
    private final SpringDataCategoryRepository springDataCategoryRepository;

    public JpaCategoryRepository(SpringDataCategoryRepository springDataCategoryRepository) {
        this.springDataCategoryRepository = springDataCategoryRepository;
    }

    @Override
    public Optional<Category> findById(Long id) {
        return springDataCategoryRepository
                .findById(id)
                .map(CategoryMapper::toDomain);
    }

    @Override
    public List<Category> list() {
        return springDataCategoryRepository
                .findAll()
                .stream()
                .map(CategoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> listBySectionId(Long sectionId) {
        return springDataCategoryRepository
                .findBySectionId(sectionId)
                .stream()
                .map(CategoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> listByLanguageCode(String languageCode) {
        return springDataCategoryRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(CategoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Category> listBySectionIdAndLanguageCode(Long sectionId, String languageCode) {
        return springDataCategoryRepository
                .findBySectionIdAndLanguageCode(sectionId, languageCode)
                .stream()
                .map(CategoryMapper::toDomain)
                .toList();
    }
}
