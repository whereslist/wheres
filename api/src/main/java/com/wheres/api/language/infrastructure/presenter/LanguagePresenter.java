package com.wheres.api.language.infrastructure.presenter;

import com.wheres.api.language.application.dto.LanguageResponseDTO;
import com.wheres.api.language.domain.entity.Language;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LanguagePresenter {

    /**
     * Presents a single Language as a LanguageResponseDTO.
     *
     * @param language The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public LanguageResponseDTO toDTO(Language language) {
        if (language == null) {
            return null;
        }
        return new LanguageResponseDTO(language.getLanguageCode(), language.getLanguageName());
    }

    /**
     * Presents a list of Language entities as a list of LanguageResponseDTO.
     *
     * @param languages The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<LanguageResponseDTO> toDTO(List<Language> languages) {
        if (languages == null) {
            return List.of();
        }
        return languages.stream()
                .map(this::toDTO)
                .toList();
    }

}
