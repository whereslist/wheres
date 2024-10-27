package com.whereslist.api.language.control;

import com.whereslist.api.language.boundary.LanguageResponseDTO;
import com.whereslist.api.language.boundary.LanguageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

@Validated
@Service
public class LanguageServiceImpl implements LanguageService {

    private final LanguageRepository languageRepository;
    private final LanguageResponseMapper languageResponseMapper;
    private final LocaleResolver localeResolver;

    public LanguageServiceImpl(LanguageRepository languageRepository,
                               LanguageResponseMapper languageResponseMapper,
                               LocaleResolver localeResolver) {
        this.languageRepository = languageRepository;
        this.languageResponseMapper = languageResponseMapper;
        this.localeResolver = localeResolver;
    }

    @Override
    public List<LanguageResponseDTO> listByLanguage() {
       return this.languageRepository.findAll().stream().map(languageResponseMapper::toDTO).toList();
    }

    @Override
    public void changeLanguage(HttpServletRequest request, HttpServletResponse response, String lang){
        Locale newLocale = Locale.forLanguageTag(lang);
        localeResolver.setLocale(request, response, newLocale);
    }

}
