package com.wheres.api.language.application.usecase;

import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.language.domain.repository.LanguageRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindLanguageByLanguageCodeUseCase {
    private final LanguageRepository languageRepository;

    public FindLanguageByLanguageCodeUseCase(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    public Language execute(String languageCode) {
        return this.languageRepository.findLanguageByLanguageCode(languageCode)
                .orElseThrow(() -> new RecordNotFoundException(languageCode));
    }
}