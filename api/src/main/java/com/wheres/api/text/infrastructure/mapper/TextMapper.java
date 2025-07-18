package com.wheres.api.text.infrastructure.mapper;

import com.wheres.api.text.domain.entity.Text;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import com.wheres.api.translation.infrastructure.mapper.TranslationMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {TranslationMapper.class}
)
public interface TextMapper {

    /**
     * Converts a TextEntity to a Text domain entity.
     *
     * @param textEntity the TextEntity to convert
     * @return the converted Text domain entity
     */
    @Mapping(source = "translationEntities", target = "translations")
    Text toDomain(TextEntity textEntity);

    /**
     * Converts a Text domain entity to a TextEntity.
     *
     * @param text the Text domain entity to convert
     * @return the converted TextEntity
     */
    @Mapping(source = "translations", target = "translationEntities")
    TextEntity toEntity(Text text);

}
