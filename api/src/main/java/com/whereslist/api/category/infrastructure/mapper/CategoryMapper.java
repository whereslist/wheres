package com.whereslist.api.category.infrastructure.mapper;

import com.whereslist.api.category.application.dto.CategoryResponseDTO;
import com.whereslist.api.category.domain.entity.Category;
import com.whereslist.api.category.infrastructure.persistence.CategoryEntity;
import com.whereslist.api.sectionCategory.infrastructure.mapper.SectionCategoryMapper;
import com.whereslist.api.translation.infrastructure.mapper.TextMapper;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public static Category toDomain(CategoryEntity entity) {
        if (entity == null) {
            return null;
        }
        var category = new Category();
        if (entity.getId() != null) {
            category.setId(entity.getId());
        }
        if (entity.getName() != null) {
            category.setName(entity.getName());
        }
        if (entity.getTextEntity() != null) {
            category.setText(TextMapper.toDomain(entity.getTextEntity()));
        }
        if (entity.getSectionCategoryEntity() != null) {
            category.setSectionCategory(SectionCategoryMapper.toDomain(entity.getSectionCategoryEntity()));
        }
        return category;
    }

    public static CategoryEntity toEntity(Category category) {
        if (category == null) {
            return null;
        }
        var entity = new CategoryEntity();
        if (category.getId() != null) {
            entity.setId(category.getId());
        }
        if (category.getName() != null) {
            entity.setName(category.getName());
        }
        if (category.getText() != null) {
            entity.setTextEntity(TextMapper.toEntity(category.getText()));
        }
        if (category.getSectionCategory() != null) {
            entity.setSectionCategoryEntity(SectionCategoryMapper.toEntity(category.getSectionCategory()));
        }
        return entity;
    }

    public static CategoryResponseDTO toDTO(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryResponseDTO(category.getId(), category.getName());
    }

}
