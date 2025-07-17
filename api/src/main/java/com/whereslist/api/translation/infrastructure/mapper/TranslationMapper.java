package com.whereslist.api.translation.infrastructure.mapper;

import com.whereslist.api.translation.domain.entity.Translation;
import com.whereslist.api.translation.infrastructure.persistence.TranslationEntity;
import org.springframework.stereotype.Component;

@Component
public class TranslationMapper {

    public static Translation toDomain(TranslationEntity entity) {
        if (entity == null) {
            return null;
        }
        var translation = new Translation();
        if (entity.getId() != null) {
            translation.setId(entity.getId());
        }
        return translation;
    }

    public static TranslationEntity toEntity(Translation translation) {
        if (translation == null) {
            return null;
        }
        var translationEntity = new TranslationEntity();
        if (translation.getId() != null) {
            translationEntity.setId(translation.getId());
        }
        return translationEntity;
    }
}
