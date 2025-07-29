package com.whereslist.api.language.control;

import com.whereslist.api.language.boundary.LanguageResponseDTO;
import com.whereslist.api.language.entity.Language;
import org.springframework.stereotype.Component;

@Component
public class LanguageResponseMapper {

    public LanguageResponseDTO toDTO(Language language) {
        if (language == null) {
            return null;
        }
        return new LanguageResponseDTO(language.getLanguageCode(), language.getLanguageName());
    }
}
