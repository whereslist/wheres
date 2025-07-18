package com.wheres.api.language.infrastructure.persistence;

import com.wheres.api.accountPreferece.boundary.AccountPreferenceService;
import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.language.domain.repository.LanguageRepository;
import com.wheres.api.language.infrastructure.mapper.LanguageMapper;
import com.wheres.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository
public class JpaLanguageRepository implements LanguageRepository {

    private final SpringDataLanguageRepository springDataLanguageRepository;
    private final AccountPreferenceService accountPreferenceService;
    private final LanguageMapper languageMapper;
    private final LocaleResolver localeResolver;

    public JpaLanguageRepository(SpringDataLanguageRepository springDataLanguageRepository,
                                 AccountPreferenceService accountPreferenceService,
                                 LanguageMapper languageMapper,
                                 LocaleResolver localeResolver) {
        this.springDataLanguageRepository = springDataLanguageRepository;
        this.accountPreferenceService = accountPreferenceService;
        this.languageMapper = languageMapper;
        this.localeResolver = localeResolver;
    }

    @Override
    public List<Language> list() {
        return this.springDataLanguageRepository
                .findAll()
                .stream()
                .map(languageMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Language> findLanguageByLanguageCode(String languageCode) {
        return this.springDataLanguageRepository
                .findByLanguageCode(languageCode)
                .map(languageMapper::toDomain);
    }

    @Override
    public void changeLanguageByLanguageCode(HttpServletRequest request, HttpServletResponse response, String lang) {
        var newLocale = Locale.forLanguageTag(lang);
        var languageEntity = this.springDataLanguageRepository
                .findByLanguageCode(lang)
                .map(languageMapper::toDomain).orElseThrow(() -> new RecordNotFoundException(lang));
        var languageDomain = languageMapper.toEntity(languageEntity);
        this.accountPreferenceService.updateLanguage(languageDomain);
        localeResolver.setLocale(request, response, newLocale);
    }

}
