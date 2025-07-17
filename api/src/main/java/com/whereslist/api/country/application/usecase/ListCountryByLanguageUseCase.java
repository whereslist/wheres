package com.whereslist.api.country.application.usecase;

import com.whereslist.api.country.application.dto.CountryResponseDTO;
import com.whereslist.api.country.domain.entity.Country;
import com.whereslist.api.country.domain.repository.CountryRepository;
import com.whereslist.api.country.infrastructure.mapper.CountryMapper;
import com.whereslist.api.shared.util.LocaleUtil;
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

    public List<CountryResponseDTO> executeAsDTO() {
        return execute()
                .stream()
                .map(CountryMapper::toDTO)
                .toList();
    }
}
