package com.wheres.api.translation.infrastructure.mapper;

import com.wheres.api.language.infrastructure.mapper.LanguageMapper;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import com.wheres.api.translation.domain.entity.Translation;
import com.wheres.api.translation.infrastructure.persistence.TranslationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {LanguageMapper.class}
)
public interface TranslationMapper {

    @Mapping(source = "languageEntity", target = "language")
    Translation toDomain(TranslationEntity entity);

    @Mapping(source = "language", target = "languageEntity")
    TranslationEntity toEntity(Translation translation);
}
