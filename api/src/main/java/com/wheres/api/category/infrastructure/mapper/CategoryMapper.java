package com.wheres.api.category.infrastructure.mapper;

import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.infrastructure.persistence.CategoryEntity;
import com.wheres.api.sectionCategory.infrastructure.mapper.SectionCategoryMapper;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                TextMapper.class,
                SectionCategoryMapper.class
        }
)
public interface CategoryMapper {

    @Mapping(source = "sectionCategoryEntity", target = "sectionCategory")
    @Mapping(source = "textEntity", target = "text")
    Category toDomain(CategoryEntity entity);

    @Mapping(source = "sectionCategory", target = "sectionCategoryEntity")
    @Mapping(source = "text", target = "textEntity")
    CategoryEntity toEntity(Category domain);
}