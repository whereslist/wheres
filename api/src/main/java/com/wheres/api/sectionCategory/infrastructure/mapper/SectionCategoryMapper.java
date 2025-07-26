package com.wheres.api.sectionCategory.infrastructure.mapper;

import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import com.wheres.api.sectionCategory.infrastructure.persistence.SectionCategoryEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                TextMapper.class,
        }
)
public interface SectionCategoryMapper {

    @Mapping(source = "textEntity", target = "text")
    SectionCategory toDomain(SectionCategoryEntity entity);

    @Mapping(source = "Text", target = "textEntity")
    SectionCategoryEntity toEntity(SectionCategory domain);
}