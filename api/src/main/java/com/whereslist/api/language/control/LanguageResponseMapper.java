package com.whereslist.api.language.control;

import com.whereslist.api.language.boundary.LanguageResponseDTO;
import com.whereslist.api.language.entity.LanguageEntity;
import org.springframework.stereotype.Component;

@Component
public class LanguageResponseMapper {

    public LanguageResponseDTO toDTO(LanguageEntity languageEntity) {
        if (languageEntity == null) {
            return null;
        }
        return new LanguageResponseDTO(languageEntity.getLanguageCode(), languageEntity.getLanguageName());
    }
}
