package com.whereslist.api.city.application.usecase;

import com.whereslist.api.city.domain.entity.City;
import com.whereslist.api.city.domain.repository.CityRepository;
import com.whereslist.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListCityByStateAndLanguageUseCase {
    private final CityRepository cityRepository;

    public ListCityByStateAndLanguageUseCase(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public List<City> execute(Long stateId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return cityRepository.listByStateId(stateId);
        }
        return cityRepository.listByStateIdAndLanguageCode(stateId, languageCodeLocale);
    }
}
