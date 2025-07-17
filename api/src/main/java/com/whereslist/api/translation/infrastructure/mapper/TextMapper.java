package com.whereslist.api.translation.infrastructure.mapper;

import com.whereslist.api.translation.domain.entity.Text;
import com.whereslist.api.translation.infrastructure.persistence.TextEntity;
import org.springframework.stereotype.Component;

@Component
public class TextMapper {

    public static Text toDomain(TextEntity entity) {
        if (entity == null) {
            return null;
        }
        var text = new Text();
        if (entity.getId() != null) {
            text.setId(entity.getId());
        }
        if (entity.getTranslationEntities() != null) {
            var translations = entity
                    .getTranslationEntities()
                    .stream()
                    .map(TranslationMapper::toDomain)
                    .toList();
            text.setTranslations(translations);
        }
        return text;
    }

    public static TextEntity toEntity(Text text) {
        if (text == null) {
            return null;
        }
        var textEntity = new TextEntity();
        if (text.getId() != null) {
            textEntity.setId(text.getId());
        }
        if (text.getTranslations() != null) {
            var translations = text
                    .getTranslations()
                    .stream()
                    .map(TranslationMapper::toEntity)
                    .toList();
            textEntity.setTranslationEntities(translations);
        }
        return textEntity;
    }

}
