package com.whereslist.api.sectionCategory.infrastructure.mapper;

import com.whereslist.api.sectionCategory.application.dto.SectionCategoryResponseDTO;
import com.whereslist.api.sectionCategory.domain.entity.SectionCategory;
import com.whereslist.api.sectionCategory.infrastructure.persistence.SectionCategoryEntity;
import com.whereslist.api.translation.infrastructure.mapper.TextMapper;
import org.springframework.stereotype.Component;

@Component
public class SectionCategoryMapper {

    public static SectionCategory toDomain(SectionCategoryEntity entity) {
        if (entity == null) {
            return null;
        }
        var sectionCategory = new SectionCategory();
        if (entity.getId() != null) {
            sectionCategory.setId(entity.getId());
        }
        if (entity.getName() != null) {
            sectionCategory.setName(entity.getName());
        }
        if (entity.getTextEntity() != null) {
            sectionCategory.setText(TextMapper.toDomain(entity.getTextEntity()));
        }
        return sectionCategory;
    }

    public static SectionCategoryEntity toEntity(SectionCategory sectionCategory) {
        if (sectionCategory == null) {
            return null;
        }
        var entity = new SectionCategoryEntity();
        if (sectionCategory.getId() != null) {
            entity.setId(sectionCategory.getId());
        }
        if (sectionCategory.getName() != null) {
            entity.setName(sectionCategory.getName());
        }
        if (sectionCategory.getText() != null) {
            entity.setTextEntity(TextMapper.toEntity(sectionCategory.getText()));
        }
        return entity;
    }

    public static SectionCategoryResponseDTO toDTO(SectionCategory sectionCategory) {
        if (sectionCategory == null) {
            return null;
        }
        return new SectionCategoryResponseDTO(sectionCategory.getId(), sectionCategory.getName());
    }

}
