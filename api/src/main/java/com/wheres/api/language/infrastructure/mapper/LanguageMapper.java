package com.wheres.api.language.infrastructure.mapper;

import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring"
)
public interface LanguageMapper {

    Language toDomain(LanguageEntity languageEntity);

    LanguageEntity toEntity(Language language);
}
