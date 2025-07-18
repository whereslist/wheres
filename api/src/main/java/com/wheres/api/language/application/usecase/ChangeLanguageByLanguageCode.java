package com.wheres.api.language.application.usecase;

import com.wheres.api.language.domain.repository.LanguageRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class ChangeLanguageByLanguageCode {
    private final LanguageRepository languageRepository;

    public ChangeLanguageByLanguageCode(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    public void execute(HttpServletRequest request, HttpServletResponse response, String lang) {
        languageRepository.changeLanguageByLanguageCode(request, response, lang);
    }
}
