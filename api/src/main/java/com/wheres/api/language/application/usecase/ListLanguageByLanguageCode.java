package com.wheres.api.language.application.usecase;

import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.language.domain.repository.LanguageRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListLanguageByLanguageCode {
    private final LanguageRepository languageRepository;

    public ListLanguageByLanguageCode(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    public List<Language> execute() {
        return languageRepository.list();
    }

}
