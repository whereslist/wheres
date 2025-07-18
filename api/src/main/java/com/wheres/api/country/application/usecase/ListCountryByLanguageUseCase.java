package com.wheres.api.country.application.usecase;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListCountryByLanguageUseCase {
    private final CountryRepository countryRepository;

    public ListCountryByLanguageUseCase(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    public List<Country> execute() {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return countryRepository.list();
        }
        return countryRepository.listByLanguageCode(languageCodeLocale);
    }
}
