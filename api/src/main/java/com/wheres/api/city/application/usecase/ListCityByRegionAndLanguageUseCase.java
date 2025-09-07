package com.wheres.api.city.application.usecase;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListCityByRegionAndLanguageUseCase {
    private final CityRepository cityRepository;

    public ListCityByRegionAndLanguageUseCase(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public List<City> execute(Long regionId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return cityRepository.listByRegionId(regionId);
        }
        return cityRepository.listByRegionIdAndLanguageCode(regionId, languageCodeLocale);
    }
}
